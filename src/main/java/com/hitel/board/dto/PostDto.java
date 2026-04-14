package com.hitel.board.dto;

import java.time.LocalDateTime;

public class PostDto {
    private Long id;
    private Integer postNo;
    private Integer boardId;
    private String boardName;
    private String title;
    private Integer authorId;
    private String username;
    private String displayName;
    private Integer categoryId;
    private String categoryName;
    private String relatedData;
    private Integer viewCount;
    private LocalDateTime writtenAt;
    private String body;
    private Integer bodyLength;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getPostNo() { return postNo; }
    public void setPostNo(Integer postNo) { this.postNo = postNo; }

    public Integer getBoardId() { return boardId; }
    public void setBoardId(Integer boardId) { this.boardId = boardId; }

    public String getBoardName() { return boardName; }
    public void setBoardName(String boardName) { this.boardName = boardName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getAuthorId() { return authorId; }
    public void setAuthorId(Integer authorId) { this.authorId = authorId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getRelatedData() { return relatedData; }
    public void setRelatedData(String relatedData) { this.relatedData = relatedData; }

    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }

    public LocalDateTime getWrittenAt() { return writtenAt; }
    public void setWrittenAt(LocalDateTime writtenAt) { this.writtenAt = writtenAt; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Integer getBodyLength() { return bodyLength; }
    public void setBodyLength(Integer bodyLength) { this.bodyLength = bodyLength; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
