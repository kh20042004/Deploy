package fit.hutech.spring.controllers;

import fit.hutech.spring.constants.OrderStatus;
import fit.hutech.spring.entities.Invoice;
import fit.hutech.spring.entities.User;
import fit.hutech.spring.repositories.IInvoiceRepository;
import fit.hutech.spring.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final IInvoiceRepository invoiceRepository;
    private final UserService userService;

    @GetMapping
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        List<Invoice> orders = invoiceRepository.findByUserOrderByInvoiceDateDesc(user);
        model.addAttribute("orders", orders);
        model.addAttribute("orderStatuses", OrderStatus.values());
        return "order/history";
    }

    @GetMapping("/{id}")
    public String orderDetail(@AuthenticationPrincipal UserDetails userDetails,
                              @PathVariable Long id, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }

        Invoice order = invoiceRepository.findById(id).orElse(null);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("orderStatuses", OrderStatus.values());
        return "order/detail";
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateOrderStatus(@PathVariable Long id,
                                     @RequestParam String status,
                                     RedirectAttributes redirectAttributes) {
        Invoice order = invoiceRepository.findById(id).orElse(null);
        if (order == null) {
            return "redirect:/orders";
        }

        try {
            OrderStatus newStatus = OrderStatus.valueOf(status);
            order.setStatus(newStatus);
            invoiceRepository.save(order);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật trạng thái đơn hàng thành: " + newStatus.getDisplayName());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Trạng thái không hợp lệ");
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(userDetails.getUsername()).orElse(null);
        if (user == null) return "redirect:/login";

        Invoice order = invoiceRepository.findById(id).orElse(null);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/orders";
        }

        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CANCELLED);
            invoiceRepository.save(order);
            redirectAttributes.addFlashAttribute("success", "Đã hủy đơn hàng thành công");
        } else {
            redirectAttributes.addFlashAttribute("error", "Chỉ có thể hủy đơn hàng đang chờ xác nhận");
        }
        return "redirect:/orders/" + id;
    }
}
