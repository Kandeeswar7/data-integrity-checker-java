package com.example.checker.controller;

import com.example.checker.service.HashService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class IntegrityController {

    @Autowired
    private HashService hashService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/process")
    public String processFile(@RequestParam("file") MultipartFile file,
                              @RequestParam("mode") String mode,
                              @RequestParam("algo") String algo,
                              Model model) {

        if (file.isEmpty()) {
            model.addAttribute("result", "No file uploaded!");
            model.addAttribute("success", false);
            return "index";
        }

        try {
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());

            if (mode.equals("save")) {
                hashService.saveHash(file, algo);
                model.addAttribute("result", "Hash saved using " + algo);
                model.addAttribute("success", true);
            } else {
                boolean isValid = hashService.verifyFile(file);
                model.addAttribute("result", isValid ? "Integrity verified!" : "Integrity check failed!");
                model.addAttribute("success", isValid);
            }
        } catch (Exception e) {
            model.addAttribute("result", "Error: " + e.getMessage());
            model.addAttribute("success", false);
        }

        return "index";
    }
}