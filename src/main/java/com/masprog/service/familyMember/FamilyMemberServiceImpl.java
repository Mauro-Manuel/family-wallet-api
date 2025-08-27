package com.masprog.service.familyMember;

import com.masprog.exceptions.APIException;
import com.masprog.model.Category;
import com.masprog.model.FamilyMember;
import com.masprog.payload.category.CategoryDTO;
import com.masprog.payload.familyMember.FamilyMemberDTO;
import com.masprog.repository.FamilyMemberRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FamilyMemberServiceImpl implements FamilyMemberService {

    @Autowired
    private FamilyMemberRepository familyMemberRepository;

    @Autowired
    private ModelMapper modelMapper;


    @Override
    public FamilyMemberDTO addFamilyMember(FamilyMemberDTO familyMemberDTO) {

        FamilyMember familyMember = modelMapper.map(familyMemberDTO, FamilyMember.class);

        FamilyMember familyMemberFromDb = familyMemberRepository.findByName(familyMember.getName());

        if(familyMemberFromDb != null)
            throw new APIException("Family Member with the name " + familyMember.getName() + " already exists");

        FamilyMember savedFamilyMember = familyMemberRepository.save(familyMember);

        return modelMapper.map(savedFamilyMember, FamilyMemberDTO.class);
    }
}
