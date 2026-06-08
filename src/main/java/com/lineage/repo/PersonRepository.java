package com.lineage.repo;

import com.lineage.domain.Person;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {

    List<Person> findByTreeId(Long treeId);

    List<Person> findByTreeIdAndDisplayNameContainingIgnoreCase(Long treeId, String q);
}
