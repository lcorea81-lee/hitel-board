package com.hitel.board.mapper;

import com.hitel.board.dto.PostDto;
import com.hitel.board.dto.SearchDto;
import com.hitel.board.dto.BoardDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper {

    /** 게시글 목록 (페이징 + 검색) */
    List<PostDto> selectPostList(SearchDto search);

    /** 게시글 총 건수 */
    long countPosts(SearchDto search);

    /** 게시글 단건 조회 */
    PostDto selectPostById(@Param("id") Long id);

    /** 게시판 목록 (글 수 포함) */
    List<BoardDto> selectBoardList();

    /** 인접 글 (이전/다음) */
    PostDto selectPrevPost(@Param("id") Long id, @Param("boardId") Integer boardId);
    PostDto selectNextPost(@Param("id") Long id, @Param("boardId") Integer boardId);
}
