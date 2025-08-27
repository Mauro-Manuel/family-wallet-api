package com.masprog.repository;

import com.masprog.model.FamilyMember;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {

    FamilyMember findByName(String name);
}
