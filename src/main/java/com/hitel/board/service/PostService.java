package com.hitel.board.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hitel.board.dto.BoardDto;
import com.hitel.board.dto.PostDto;
import com.hitel.board.dto.SearchDto;
import com.hitel.board.mapper.PostMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final PostMapper postMapper;

    public PostService(PostMapper postMapper) {
        this.postMapper = postMapper;
    }

    public PageInfo<PostDto> getPostList(SearchDto search) {
        PageHelper.startPage(search.getPage(), search.getSize());
        List<PostDto> list = postMapper.selectPostList(search);
        return new PageInfo<>(list, 10);
    }

    public PostDto getPost(Long id) {
        return postMapper.selectPostById(id);
    }

    public PostDto getPrevPost(Long id, Integer boardId) {
        return postMapper.selectPrevPost(id, boardId);
    }

    public PostDto getNextPost(Long id, Integer boardId) {
        return postMapper.selectNextPost(id, boardId);
    }

    public List<BoardDto> getBoardList() {
        return postMapper.selectBoardList();
    }
}
