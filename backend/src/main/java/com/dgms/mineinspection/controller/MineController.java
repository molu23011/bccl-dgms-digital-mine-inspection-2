package com.dgms.mineinspection.controller;

import com.dgms.mineinspection.entity.Mine;
import com.dgms.mineinspection.repository.MineRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mines")
public class MineController {

    private final MineRepository mineRepository;

    public MineController(MineRepository mineRepository) {
        this.mineRepository = mineRepository;
    }

    @GetMapping
    public List<Mine> list() {
        return mineRepository.findAll();
    }
}
