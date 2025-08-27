package com.masprog.payload.familyMember;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FamilyMemberDTO {

    private String name;
    private BigDecimal monthlySalary;
}
