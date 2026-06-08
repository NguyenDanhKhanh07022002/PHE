package com.lineage.service;

import com.lineage.domain.Relation;
import com.lineage.domain.RelationType;
import com.lineage.repo.RelationRepository;
import com.lineage.web.ApiException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RelationGraphService {

    private final RelationRepository relationRepository;

    /** personA is parent of personB for PARENT_OF */
    public void assertNoParentCycle(Long treeId, Long parentId, Long childId) {
        if (parentId.equals(childId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể là cha mẹ của chính mình");
        }
        var relations = relationRepository.findByTreeId(treeId);
        Map<Long, List<Long>> parentToChildren = new HashMap<>();
        for (Relation r : relations) {
            if (r.getRelationType() == RelationType.PARENT_OF) {
                parentToChildren
                        .computeIfAbsent(r.getPersonA().getId(), k -> new ArrayList<>())
                        .add(r.getPersonB().getId());
            }
        }
        Deque<Long> q = new ArrayDeque<>();
        q.add(childId);
        Set<Long> seen = new HashSet<>();
        seen.add(childId);
        while (!q.isEmpty()) {
            var cur = q.removeFirst();
            if (cur.equals(parentId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Quan hệ cha-con tạo chu trình");
            }
            for (Long next : parentToChildren.getOrDefault(cur, List.of())) {
                if (seen.add(next)) {
                    q.addLast(next);
                }
            }
        }
    }
}
