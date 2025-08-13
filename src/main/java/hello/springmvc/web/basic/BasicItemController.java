package hello.springmvc.web.basic;

import hello.springmvc.domain.item.Item;
import hello.springmvc.domain.item.ItemRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/basic/items")
@RequiredArgsConstructor
public class BasicItemController {
    private final ItemRepository itemRepository;

//    @Autowired -> 생성자가 한 개면 생략 가능

//    public BasicItemController(ItemRepository itemRepository) { -> @RequiredArgsConstructor 사용하면 final이 붙은 변수 생성자 만들어줌!
//        this.itemRepository = itemRepository;
//    }

    //아이템 목록 조회
    @GetMapping
    public String items(Model model) {
        List<Item> itemList = itemRepository.findAll();
        model.addAttribute("itemList", itemList);
        return "/basic/items";
    }

    //아이템 상세 조회
    @GetMapping("/{itemId}")
    public String item(@PathVariable long itemId, Model model) {
        Item item = itemRepository.findById(itemId);
        model.addAttribute("item", item);
        return "/basic/item";
    }

    //상품 추가 폼
    @GetMapping("/add")
    public String addForm() {
        return "/basic/addForm";
    }

//    @PostMapping("/add")
    public String addItemV1(@RequestParam String name,
                       @RequestParam Integer price,
                       @RequestParam Integer quantity,
                       Model model) {
        Item item = new Item(name, price, quantity);
        itemRepository.save(item);
        model.addAttribute("item", item);

        return "/basic/item";
    }

//    @PostMapping("/add")
    public String addItemV2(@ModelAttribute("item") Item item) {
//      @ModelAttribute 가 new Item() 하고 set 까지 다 해줌
        itemRepository.save(item);
//        model.addAttribute("item", item); <- 이 역할까지 @ModelAttribute 가 해줌
//        그래서 매개변수 Model model도 날려도 됨

        return "/basic/item";
    }

//    @PostMapping("/add")
    public String addItemV3(@ModelAttribute Item item) {
//     @ModelAttribute name명 안 정하면 클래스(Item)의 앞글자만 소문자로 바꿔서 model에 넣어줌 -> name안써도 ㄱㅊ
        itemRepository.save(item);
        return "/basic/item";
    }

//    @PostMapping("/add")
    public String addItemV4(Item item) {
//     String 같은 단순 타입이 오면 @RequestParam 같은 애가 자동 적용되고, 임의의 객체 넣으면 @ModelAttribute 적용 됨
        itemRepository.save(item);
        return "/basic/item";
    }

    //PRG
//    @PostMapping("/add")
    public String addItemV5(Item item) {
//     새로고침 했을 때 계속 들어가는 문제를 막음 => redirect 사용 (PRG 방식)
        itemRepository.save(item);
        return "redirect:/basic/items/" + item.getId();
    }

    //저장 잘 됐는지 확인 + URL 인코딩 문제 없게 수정
    @PostMapping("/add")
    public String addItemV6(Item item, RedirectAttributes redirectAttributes) {
        Item savedItem = itemRepository.save(item);
        redirectAttributes.addAttribute("itemId", savedItem.getId());
        redirectAttributes.addAttribute("status", true);
        return "redirect:/basic/items/{itemId}"; //addAtribute 한거 자동으로 들어감
        // + 남은 것(status)은 URL뒤에 ?0 형태로 들어감
    }

    //상품 정보 수정
    @GetMapping("/{itemId}/edit")
    public String editForm(@PathVariable Long itemId, Model model) {
        Item item = itemRepository.findById(itemId);
        model.addAttribute("item", item);
        return "/basic/editForm";
    }

    @PostMapping("/{itemId}/edit")
    public String editItem(@PathVariable Long itemId, @ModelAttribute Item item) {
        itemRepository.updateItem(itemId, item);
        return "redirect:/basic/items/{itemId}";
    }

    //테스트용 데이터 추가
    @PostConstruct
    public void init() {
        itemRepository.save(new Item("itemA", 10000, 10));
        itemRepository.save(new Item("itemB", 20000, 20));
    }
}
