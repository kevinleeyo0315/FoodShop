package com.demo.controller;

import com.demo.entity.*;
import com.demo.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {
	private final ProductRepository productRepository;

	public CartController(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@SuppressWarnings("unchecked")
	// 功能：執行「cart」這個步驟並回傳處理結果。
	private List<CartItem> cart(HttpSession s) {
		Object o = s.getAttribute("cart");
		if (o == null) {
			List<CartItem> c = new ArrayList<>();
			s.setAttribute("cart", c);
			return c;
		}
		return (List<CartItem>) o;
	}

	@GetMapping
	// 功能：執行「view」這個步驟並回傳處理結果。
	public String view(HttpSession s, Model m) {
		List<CartItem> c = cart(s);
		m.addAttribute("cart", c);
		m.addAttribute("cartTotal", c.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
		return "cart/cart";
	}

	@PostMapping("/add/{id}")
	// 功能：新增資料或加入購物車。
	public String add(@PathVariable Long id, @RequestParam(defaultValue = "1") int quantity, HttpSession s) {
		Product p = productRepository.findById(id).orElse(null);
		if (p != null) {
			List<CartItem> c = cart(s);
			CartItem found = c.stream().filter(x -> x.getProduct().getId().equals(id)).findFirst().orElse(null);
			if (found == null)
				c.add(new CartItem(p, Math.max(1, quantity)));
			else
				found.setQuantity(found.getQuantity() + Math.max(1, quantity));
		}
		return "redirect:/cart";
	}

	@PostMapping("/update/{id}")
	// 功能：更新既有資料。
	public String update(@PathVariable Long id, @RequestParam int quantity, HttpSession s) {
		List<CartItem> c = cart(s);
		if (quantity <= 0)
			c.removeIf(x -> x.getProduct().getId().equals(id));
		else
			c.stream().filter(x -> x.getProduct().getId().equals(id)).findFirst()
					.ifPresent(x -> x.setQuantity(quantity));
		return "redirect:/cart";
	}

	@PostMapping("/remove/{id}")
	// 功能：移除指定資料。
	public String remove(@PathVariable Long id, HttpSession s) {
		cart(s).removeIf(x -> x.getProduct().getId().equals(id));
		return "redirect:/cart";
	}
}
