package com.lineage.service;

import com.lineage.repo.ClanMatchOptInRepository;
import com.lineage.web.dto.UserDtos;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClanMatchingService {

    private final ClanMatchOptInRepository clanMatchOptInRepository;
    private final TreeAccessService accessService;

    @Transactional(readOnly = true)
    public List<UserDtos.ClanMatchHint> matchesForCurrentUser() {
        var u = accessService.currentUser().getUser();
        var mine = clanMatchOptInRepository.findById(u.getId()).filter(x -> x.isEnabled());
        if (mine.isEmpty()
                || mine.get().getSurname() == null
                || mine.get().getRegion() == null) {
            return List.of();
        }
        var m = mine.get();
        return clanMatchOptInRepository
                .findByEnabledIsTrueAndSurnameIgnoreCaseAndRegionIgnoreCase(m.getSurname(), m.getRegion())
                .stream()
                .filter(x -> !x.getUserId().equals(u.getId()))
                .map(
                        x ->
                                new UserDtos.ClanMatchHint(
                                        x.getUserId(),
                                        x.getRegion(),
                                        "Có thể cùng họ và khu vực — kết nối thủ công"))
                .toList();
    }
}
