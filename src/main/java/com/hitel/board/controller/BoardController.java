package com.hitel.board.controller;

import com.github.pagehelper.PageInfo;
import com.hitel.board.dto.PostDto;
import com.hitel.board.dto.SearchDto;
import com.hitel.board.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/board")
public class BoardController {

    private final PostService postService;

    public BoardController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping({"", "/", "/list"})
    public String list(SearchDto search, Model model) {
        PageInfo<PostDto> pageInfo = postService.getPostList(search);
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("search", search);
        model.addAttribute("boards", postService.getBoardList());
        return "board/list";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, SearchDto search, Model model) {
        PostDto post = postService.getPost(id);
        if (post == null) return "redirect:/board/list";

        // 하단 목록: boardId 없이 전체 검색
        SearchDto listSearch = new SearchDto();
        listSearch.setBoardId(null);  // 항상 전체 게시판
        listSearch.setKeyword(search.getKeyword());
        listSearch.setAuthorName(search.getAuthorName());
        listSearch.setDateFrom(search.getDateFrom());
        listSearch.setDateTo(search.getDateTo());
        listSearch.setPage(search.getPage() > 0 ? search.getPage() : 1);
        listSearch.setSize(15);

        PageInfo<PostDto> pageInfo = postService.getPostList(listSearch);

        model.addAttribute("post", post);
        model.addAttribute("prev", postService.getPrevPost(id, post.getBoardId()));
        model.addAttribute("next", postService.getNextPost(id, post.getBoardId()));
        model.addAttribute("search", search);
        model.addAttribute("listSearch", listSearch);
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("boards", postService.getBoardList());
        return "board/view";
    }
}
