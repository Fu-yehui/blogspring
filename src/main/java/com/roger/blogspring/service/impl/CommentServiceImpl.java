package com.roger.blogspring.service.impl;

import com.roger.blogspring.constant.ImagePath;
import com.roger.blogspring.dao.CommentDao;
import com.roger.blogspring.dao.UserDao;
import com.roger.blogspring.dto.ListDto;
import com.roger.blogspring.dto.comment.CommentDto;
import com.roger.blogspring.dto.comment.CommentQueryCondition;
import com.roger.blogspring.dto.comment.CommentQueryDto;
import com.roger.blogspring.entity.Comment;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.service.CommentService;
import com.roger.blogspring.util.DateUtil;
import com.roger.blogspring.util.ImageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentDao commentDao;
    @Autowired
    private UserDao userDao;


    @Override
    public List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto) {
        int flag = 0;
        if (flag == 1) {
            return queryRootCommentsByArticleIdAndTreeChildrens(commentQueryDto);
        } else {
            return queryRootCommentsByArticleIdNotTreeChildrens(commentQueryDto);
        }
    }

    public List<CommentDto> queryRootCommentsByArticleIdAndTreeChildrens(CommentQueryDto commentQueryDto) {
        validateQueryParams(commentQueryDto);
        CommentQueryCondition queryCondition = convertToQueryCondition(commentQueryDto);
        // 一次读取所有comments,直接操作该list，不需要再多次进行数据库查询
        List<CommentDto> allComments = commentDao.queryAllCommentsByArticle(queryCondition).stream().map(this::convertToCommentDto).collect(Collectors.toList());
        List<CommentDto> rootComments = allComments.stream().filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
        return rootComments.stream().map(
                commentDto -> {
                    buildeTreeChildrens(commentDto, allComments, 0);
                    return commentDto;
                }
        ).collect(Collectors.toList());
    }

    public void buildeTreeChildrens(CommentDto commentDto, List<CommentDto> allComments, int total) {
        List<CommentDto> childrens = allComments.stream().filter(comment -> commentDto.getId().equals(comment.getParentId()))
                .collect(Collectors.toList());
        if (childrens.size() == 0) {
            commentDto.setChildrens(null);
            return;
        }

        final int totalChildren = total + childrens.size();
        childrens.stream().forEach(comment -> buildeTreeChildrens(comment, allComments, totalChildren));
        commentDto.setChildrens(ListDto.of(childrens, childrens.size()));


    }

    // 查询所有根评论,子评论不已树形结构存放
    public List<CommentDto> queryRootCommentsByArticleIdNotTreeChildrens(CommentQueryDto commentQueryDto) {
        validateQueryParams(commentQueryDto);
        CommentQueryCondition queryCondition = convertToQueryCondition(commentQueryDto);
        // 一次读取所有comments,直接操作该list，不需要再多次进行数据库查询
        List<CommentDto> allComments = commentDao.queryAllCommentsByArticle(queryCondition).stream().map(this::convertToCommentDto).collect(Collectors.toList());
        List<CommentDto> rootComments = allComments.stream().filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
        rootComments.stream().forEach(rootComment -> {
                    List<CommentDto> childrens = new ArrayList<>();
                    buildeChildrens(rootComment, allComments, childrens);
                    rootComment.setChildrens(ListDto.of(childrens, childrens.size()));
                }
        );
        return rootComments;
    }

    public void buildeChildrens(CommentDto commentDto, List<CommentDto> allComments, List<CommentDto> childrensAll) {
        List<CommentDto> childrens = allComments.stream().filter(comment -> commentDto.getId().equals(comment.getParentId()))
                .collect(Collectors.toList());
        if (childrens.size() == 0) {
            commentDto.setChildrens(null);
            return ;
        }
        childrensAll.addAll(childrens);
        for (CommentDto comment : childrens) {
            buildeChildrens(comment, allComments, childrensAll);
        }
    }

    @Override
    public int countRootCommentsByArticleId(Long articleId) {
        return commentDao.countRootCommentsByArticleId(articleId);
    }

    public int countChildrenCommentByParentId(Long parentId) {
        return commentDao.countChildrenCommentByParentId(parentId);
    }

    private void validateQueryParams(CommentQueryDto commentQueryDto) {
        //
    }

    private CommentDto convertToCommentDto(Comment comment) {
        CommentDto commentDto = new CommentDto();
        commentDto.setId(comment.getId());
        commentDto.setContent(comment.getContent());
        commentDto.setArticleId(comment.getArticleId());
        commentDto.setUserId(comment.getUserId());
        User user = userDao.getUserById(comment.getUserId());
        commentDto.setUsername(user.getUsername());
        commentDto.setUserAvatar(handleImage(user.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
        commentDto.setParentId(comment.getParentId());
        if (comment.getParentId() != null) {
            User parentUser = userDao.getUserById(comment.getParentId());
            if (parentUser != null) {
                commentDto.setParentUsername(parentUser.getUsername());
                commentDto.setParentAvatar(handleImage(parentUser.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
            } else {
                commentDto.setParentUsername("该用户已被删除");
                System.err.println("comment id:" + comment.getId() + "的parent id:" + comment.getParentId() + "不存在!!!");
            }
        }
        commentDto.setLikeCount(comment.getLikeCount());
        commentDto.setCreatedTime(DateUtil.format(comment.getCreatedTime()));
        return commentDto;

    }

    private String handleImage(String path, ImagePath imagePath) {
        if (path == null || path.equals("")) {
            return "";
        } else {
            return ImageUtil.getBase64(path, imagePath);
        }
    }

    private CommentQueryCondition convertToQueryCondition(CommentQueryDto commentQueryDto) {
        CommentQueryCondition condition = new CommentQueryCondition();
        condition.setArticleId(commentQueryDto.getArticleId());
        condition.setOffset(commentQueryDto.getPageNum() > 1 ? commentQueryDto.getPageNum() - 1 : 0);
        condition.setSize(commentQueryDto.getPageSize() == 0 ? 10 : commentQueryDto.getPageSize());
        StringBuilder sb = new StringBuilder("order by ");
        if (commentQueryDto.isSortByLikeCount()) {
            sb.append("like_count");
        } else {
            sb.append("created_time");
        }
        sb.append(commentQueryDto.isSortByAsc() ? " desc" : " asc");
        condition.setOrderByClause(sb.toString());
        return condition;

    }
}