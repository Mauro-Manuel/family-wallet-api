package com.masprog.controller;

import com.masprog.controller.docs.FamilyMemberControllerDocs;
import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.familyMember.FamilyMemberDTO;
import com.masprog.service.familyMember.FamilyMemberService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/familyMembers")
@Tag(name = "Membro Familiar", description = "Endpoint para adicionar membro familiar")
public class FamilyMemberController implements FamilyMemberControllerDocs {

    @Autowired
    private FamilyMemberService familyMemberService;

    @PostMapping
    public ResponseEntity<FamilyMemberDTO> addCategory(@RequestBody FamilyMemberDTO familyMemberDTO) {
        FamilyMemberDTO savedFamilyMemberDTO = familyMemberService.addFamilyMember(familyMemberDTO);
        return new ResponseEntity<>(savedFamilyMemberDTO, HttpStatus.CREATED);
    }
}
