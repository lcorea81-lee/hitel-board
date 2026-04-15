package com.hitel.board.controller;

import com.hitel.board.dto.AllowedIpDto;
import com.hitel.board.service.IpAccessService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ip")
public class IpAdminController {

    private final IpAccessService ipAccessService;

    public IpAdminController(IpAccessService ipAccessService) {
        this.ipAccessService = ipAccessService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ipList", ipAccessService.getAll());
        model.addAttribute("form", new AllowedIpDto());
        return "admin/ip";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute AllowedIpDto form, RedirectAttributes ra) {
        form.setEnabled(true);
        ipAccessService.add(form);
        ra.addFlashAttribute("msg", "IP 추가 완료: " + form.getIpAddress());
        return "redirect:/admin/ip";
    }

    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Long id,
                         @RequestParam boolean enabled,
                         RedirectAttributes ra) {
        ipAccessService.toggleEnabled(id, enabled);
        ra.addFlashAttribute("msg", "상태 변경 완료");
        return "redirect:/admin/ip";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        ipAccessService.delete(id);
        ra.addFlashAttribute("msg", "IP 삭제 완료");
        return "redirect:/admin/ip";
    }
}
