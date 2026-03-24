package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.Member;
import com.elevationchurch.dcms.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    // 1. Bring in the database connection tool we just created
    @Autowired
    private MemberRepository memberRepository;

    @PostMapping("/register")
    public String registerMember(@RequestBody Member newMember) {

        
        // 2. Save the new member directly to the MySQL database!
        memberRepository.save(newMember);
        
        // 3. Print to the terminal just so we can see it worked
        System.out.println("SUCCESS! Saved to MySQL: " + newMember.getFirstName() + " " + newMember.getLastName());
        
        // 4. Send a success message back to the HTML page
        return "{\"message\": \"Member successfully registered and saved to MySQL!\"}";
    }
    // 1. Get all members from MySQL to display in the HTML table
    @GetMapping("/all")
    public java.util.List<Member> getAllMembers() {
        // memberRepository.findAll() automatically writes the "SELECT * FROM members" SQL!
        return memberRepository.findAll(); 
    }
    // 2. Delete a member from MySQL
    @DeleteMapping("/{id}")
    public String deleteMember(@PathVariable Long id) {
        memberRepository.deleteById(id);
        System.out.println("Deleted member with ID: " + id);
        return "{\"message\": \"Member successfully removed.\"}";
    }

    // 3. Update an existing member in MySQL
    @PutMapping("/{id}")
    public String updateMember(@PathVariable Long id, @RequestBody Member updatedData) {
        return memberRepository.findById(id).map(existingMember -> {
            // Overwrite the old data with the new data
            existingMember.setFirstName(updatedData.getFirstName());
            existingMember.setLastName(updatedData.getLastName());
            existingMember.setEmail(updatedData.getEmail());
            existingMember.setPhone(updatedData.getPhone());
            existingMember.setMinistry(updatedData.getMinistry());
            
            memberRepository.save(existingMember); // Save the changes
            return "{\"message\": \"Member successfully updated!\"}";
        }).orElse("{\"message\": \"Error: Member not found.\"}");
    }
}