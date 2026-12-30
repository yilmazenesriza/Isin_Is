package com.isininis.merkezi;

import com.isininis.auth.CurrentUser;
import com.isininis.domain.MerkeziPreferenceList;
import com.isininis.domain.UserAccount;
import com.isininis.repo.MerkeziPreferenceListRepository;
import com.isininis.repo.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MerkeziPreferenceService {
    private static final int MAX_INPUT = 100;

    private final MerkeziCatalog catalog;
    private final CurrentUser currentUser;
    private final UserAccountRepository users;
    private final MerkeziPreferenceListRepository lists;
    private volatile Map<String, MerkeziCatalog.Cadre> index;

    public MerkeziPreferenceService(MerkeziCatalog catalog, CurrentUser currentUser, UserAccountRepository users,
                                    MerkeziPreferenceListRepository lists) {
        this.catalog = catalog;
        this.currentUser = currentUser;
        this.users = users;
        this.lists = lists;
    }

    @Transactional(readOnly = true)
    public PreferenceView current() {
        UserAccount user = currentUser.require();
        MerkeziCatalog.Catalog data = ready();
        MerkeziPreferenceList row = lists.findByUserIdAndCatalogCode(user.getId(), data.code()).orElse(null);
        return view(user, data, row, false, 0, List.of());
    }

    /** Replaces the list when {@code revision} still matches the stored one. */
    @Transactional
    public PreferenceView save(String account, List<String> codes, Long revision) {
        MerkeziCatalog.Catalog data = ready();
        if (codes == null || revision == null) {
            throw new IllegalArgumentException("Tercih listesi eksik gönderildi.");
        }
        checkSize(codes);
        Map<String, MerkeziCatalog.Cadre> known = cadres(data);
        Set<String> next = new LinkedHashSet<>();
        for (String code : codes) {
            if (code == null || !known.containsKey(code)) {
                throw new IllegalArgumentException("Listede bu kılavuzda olmayan bir tercih kodu var.");
            }
            next.add(code);
        }
        if (next.size() > data.maxPreferences()) {
            throw new IllegalArgumentException("En çok " + data.maxPreferences() + " tercih ekleyebilirsin.");
        }
        UserAccount user = lockAccount(account);
        MerkeziPreferenceList row = lists.findByUserIdAndCatalogCode(user.getId(), data.code()).orElse(null);
        List<String> stored = row == null ? List.of() : row.codeList();
        List<String> wanted = List.copyOf(next);
        if (stored.equals(wanted)) {
            return view(user, data, row, false, 0, List.of());
        }
        long current = row == null ? 0 : row.getRevision();
        if (current != revision) {
            return view(user, data, row, true, 0, List.of());
        }
        return view(user, data, write(user, data, row, wanted), false, 0, List.of());
    }

    /** Appends codes kept in a browser after the codes already on the account. */
    @Transactional
    public PreferenceView merge(String account, List<String> codes) {
        MerkeziCatalog.Catalog data = ready();
        List<String> incoming = codes == null ? List.of() : codes;
        checkSize(incoming);
        Map<String, MerkeziCatalog.Cadre> known = cadres(data);
        UserAccount user = lockAccount(account);
        MerkeziPreferenceList row = lists.findByUserIdAndCatalogCode(user.getId(), data.code()).orElse(null);
        List<String> merged = new ArrayList<>(row == null ? List.of() : row.codeList());
        List<String> skipped = new ArrayList<>();
        int added = 0;
        for (String code : new LinkedHashSet<>(incoming)) {
            if (code == null || !known.containsKey(code) || merged.contains(code)) {
                continue;
            }
            if (merged.size() >= data.maxPreferences()) {
                skipped.add(code);
                continue;
            }
            merged.add(code);
            added++;
        }
        if (added > 0) {
            row = write(user, data, row, merged);
        }
        return view(user, data, row, false, added, List.copyOf(skipped));
    }

    private UserAccount lockAccount(String account) {
        UserAccount user = currentUser.require();
        if (account == null || !account.equalsIgnoreCase(user.getEmail())) {
            throw new IllegalArgumentException("Oturumdaki hesap değişti. Sayfayı yenile.");
        }
        if (user.getPrivacyAcceptedAt() == null || user.getTermsAcceptedAt() == null) {
            throw new IllegalArgumentException("Devam etmek için onayları tamamla.");
        }
        return users.lockById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Giriş yapman gerekiyor."));
    }

    private MerkeziPreferenceList write(UserAccount user, MerkeziCatalog.Catalog data, MerkeziPreferenceList row,
                                        List<String> codes) {
        MerkeziPreferenceList target = row;
        if (target == null) {
            target = new MerkeziPreferenceList();
            target.setUser(user);
            target.setCatalogCode(data.code());
        }
        target.setCodeList(codes);
        target.setRevision(target.getRevision() + 1);
        target.setUpdatedAt(Instant.now());
        return lists.save(target);
    }

    private PreferenceView view(UserAccount user, MerkeziCatalog.Catalog data, MerkeziPreferenceList row,
                                boolean conflict, int added, List<String> skipped) {
        List<String> codes = row == null ? List.of() : List.copyOf(row.codeList());
        Map<String, MerkeziCatalog.Cadre> known = cadres(data);
        List<SavedCadre> saved = new ArrayList<>();
        for (String code : codes) {
            MerkeziCatalog.Cadre cadre = known.get(code);
            if (cadre != null) {
                saved.add(new SavedCadre(cadre.code(), cadre.title(), cadre.organization(), cadre.city()));
            }
        }
        return new PreferenceView(user.getEmail(), codes, row == null ? 0 : row.getRevision(), saved,
                conflict, added, skipped);
    }

    private MerkeziCatalog.Catalog ready() {
        MerkeziCatalog.Catalog data = catalog.current();
        if (!data.ready()) {
            throw new IllegalArgumentException("Merkezi atama kadroları henüz yüklenmedi.");
        }
        return data;
    }

    private static void checkSize(List<String> codes) {
        if (codes.size() > MAX_INPUT) {
            throw new IllegalArgumentException("Tercih listesi çok uzun.");
        }
    }

    private Map<String, MerkeziCatalog.Cadre> cadres(MerkeziCatalog.Catalog data) {
        Map<String, MerkeziCatalog.Cadre> map = index;
        if (map == null) {
            map = new HashMap<>();
            for (MerkeziCatalog.Cadre cadre : data.cadres()) {
                map.put(cadre.code(), cadre);
            }
            index = map;
        }
        return map;
    }

    public record SavedCadre(String code, String title, String organization, String city) {}

    public record PreferenceView(
            String account,
            List<String> codes,
            long revision,
            List<SavedCadre> cadres,
            boolean conflict,
            int added,
            List<String> skipped
    ) {}
}
