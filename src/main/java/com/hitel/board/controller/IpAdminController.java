package com.hitel.board.controller;

import com.hitel.board.dto.AllowedIpDto;
import com.hitel.board.service.IpAccessService;
import com.hitel.board.service.NginxReloadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ip")
public class IpAdminController {

    private final IpAccessService ipAccessService;
    private final NginxReloadService nginxReloadService;

    public IpAdminController(IpAccessService ipAccessService,
                              NginxReloadService nginxReloadService) {
        this.ipAccessService = ipAccessService;
        this.nginxReloadService = nginxReloadService;
    }

    /** 목록 */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("ipList", ipAccessService.getAll());
        model.addAttribute("form", new AllowedIpDto());
        return "admin/ip";
    }

    /** 추가 */
    @PostMapping("/add")
    public String add(@ModelAttribute AllowedIpDto form, RedirectAttributes ra) {
        form.setEnabled(true);
        ipAccessService.add(form);
        nginxReloadService.syncNow();   // nginx 즉시 반영
        ra.addFlashAttribute("msg", "IP 추가 완료: " + form.getIpAddress());
        return "redirect:/admin/ip";
    }

    /** 활성/비활성 토글 */
    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Long id,
                         @RequestParam boolean enabled,
                         RedirectAttributes ra) {
        ipAccessService.toggleEnabled(id, enabled);
        nginxReloadService.syncNow();   // nginx 즉시 반영
        ra.addFlashAttribute("msg", "상태 변경 완료");
        return "redirect:/admin/ip";
    }

    /** 삭제 */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        ipAccessService.delete(id);
        nginxReloadService.syncNow();   // nginx 즉시 반영
        ra.addFlashAttribute("msg", "IP 삭제 완료");
        return "redirect:/admin/ip";
    }
}
