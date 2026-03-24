package com.elevationchurch.dcms.controller;

import com.elevationchurch.dcms.model.MinistryGroup;
import com.elevationchurch.dcms.repository.MinistryGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class MinistryGroupController {

    @Autowired
    private MinistryGroupRepository groupRepository;

    // 1. CREATE a new Ministry Group
    @PostMapping("/create")
    public String createGroup(@RequestBody MinistryGroup newGroup) {
        groupRepository.save(newGroup);
        return "{\"message\": \"Ministry Group successfully created!\"}";
    }

    // 2. READ all Ministry Groups
    @GetMapping("/all")
    public List<MinistryGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    // 3. DELETE a Ministry Group
    @DeleteMapping("/{id}")
    public String deleteGroup(@PathVariable Long id) {
        groupRepository.deleteById(id);
        return "{\"message\": \"Ministry Group successfully removed.\"}";
    }
}