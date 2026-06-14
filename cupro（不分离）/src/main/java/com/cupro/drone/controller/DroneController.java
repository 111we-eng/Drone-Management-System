package com.cupro.drone.controller;

import com.cupro.drone.domain.Drone;
import com.cupro.drone.service.DroneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;

@Controller
@RequestMapping("/drone")
public class DroneController {

    @Autowired
    private DroneService droneService;

    @GetMapping("/list")
    public String listDrones(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("drones", droneService.searchDrones(keyword));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("drones", droneService.getAllDrones());
        }
        return "drone/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Drone drone = droneService.getDroneById(id);
        if (drone == null) {
            return "redirect:/drone/list";
        }
        model.addAttribute("drone", drone);
        return "drone/detail";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("drone", new Drone());
        model.addAttribute("action", "add");
        return "drone/form";
    }

    @GetMapping("/generate")
    public String generateDrone(Model model) {
        Drone drone = droneService.generateDroneInfo();
        model.addAttribute("drone", drone);
        model.addAttribute("action", "add");
        return "drone/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Drone drone, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", drone.getId() == null ? "add" : "edit");
            return "drone/form";
        }

        if (drone.getId() == null) {
            droneService.addDrone(drone);
        } else {
            droneService.updateDrone(drone);
        }
        return "redirect:/drone/list";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Drone drone = droneService.getDroneById(id);
        if (drone == null) {
            return "redirect:/drone/list";
        }
        model.addAttribute("drone", drone);
        model.addAttribute("action", "edit");
        return "drone/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute Drone drone, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", "edit");
            return "drone/form";
        }
        droneService.updateDrone(drone);
        return "redirect:/drone/list";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        droneService.deleteDrone(id);
        return "redirect:/drone/list";
    }
}
