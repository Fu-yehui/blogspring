package com.roger.blogspring.service.impl;

import com.roger.blogspring.constant.ImagePath;
import com.roger.blogspring.dao.CommentDao;
import com.roger.blogspring.dao.UserDao;
import com.roger.blogspring.dto.DeactivatedUser;
import com.roger.blogspring.dto.ListDto;
import com.roger.blogspring.dto.comment.CommentCounter;
import com.roger.blogspring.dto.comment.CommentDto;
import com.roger.blogspring.dto.comment.CommentQueryCondition;
import com.roger.blogspring.dto.comment.CommentQueryDto;
import com.roger.blogspring.entity.Comment;
import com.roger.blogspring.entity.User;
import com.roger.blogspring.service.CommentService;
import com.roger.blogspring.util.DateUtil;
import com.roger.blogspring.util.ImageUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentDao commentDao;
    @Autowired
    private UserDao userDao;
    private static final Logger LOGGER = LoggerFactory.getLogger(CommentServiceImpl.class);


//    @Override
//    public List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto) {
//        int flag = 0;
//        if (flag == 1) {
//            return queryRootCommentsByArticleIdAndTreeChildrens(commentQueryDto);
//        } else {
//            return queryRootCommentsByArticleIdNotTreeChildrens(commentQueryDto);
//        }
//    }

//    public List<CommentDto> queryRootCommentsByArticleIdAndTreeChildrens(CommentQueryDto commentQueryDto) {
//        validateQueryParams(commentQueryDto);
//        CommentQueryCondition queryCondition = convertToQueryCondition(commentQueryDto);
//        // 一次读取所有comments,直接操作该list，不需要再多次进行数据库查询
//        List<CommentDto> allComments = commentDao.queryAllCommentsByArticle(queryCondition).stream().map(this::convertToCommentDto).collect(Collectors.toList());
//        List<CommentDto> rootComments = allComments.stream().filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
//        return rootComments.stream().map(
//                commentDto -> {
//                    buildeTreeChildrens(commentDto, allComments, 0);
//                    return commentDto;
//                }
//        ).collect(Collectors.toList());
//    }

//    public void buildeTreeChildrens(CommentDto commentDto, List<CommentDto> allComments, int total) {
//        List<CommentDto> childrens = allComments.stream().filter(comment -> commentDto.getId().equals(comment.getParentId()))
//                .collect(Collectors.toList());
//        if (childrens.size() == 0) {
//            commentDto.setChildrens(null);
//            return;
//        }
//
//        final int totalChildren = total + childrens.size();
//        childrens.stream().forEach(comment -> buildeTreeChildrens(comment, allComments, totalChildren));
//        commentDto.setChildrens(ListDto.of(childrens, childrens.size()));
//
//
//    }

    // 查询所有根评论,子评论不已树形结构存放
//    public List<CommentDto> queryRootCommentsByArticleIdNotTreeChildrens(CommentQueryDto commentQueryDto) {
//        validateQueryParams(commentQueryDto);
//        CommentQueryCondition queryCondition = convertToQueryCondition(commentQueryDto);
//        // 一次读取所有comments,直接操作该list，不需要再多次进行数据库查询
//        List<CommentDto> allComments = commentDao.queryAllCommentsByArticle(queryCondition).stream().map(this::convertToCommentDto).collect(Collectors.toList());
//        List<CommentDto> rootComments = allComments.stream().filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
//        rootComments.stream().forEach(rootComment -> {
//                    List<CommentDto> childrens = new ArrayList<>();
//                    buildeChildrens(rootComment, allComments, childrens);
//                    rootComment.setChildrens(ListDto.of(childrens, childrens.size()));
//                }
//        );
//        return rootComments;
//    }


    /*
     1. 分页查询根评论 - 1次SQL
      2. 批量查询所有子评论（使用 root_id IN (...)） - 1次SQL
      3. 批量查询用户信息（使用 id IN (...)） - 1次SQL
      4. 内存中分组和组装数据

     */
    @Override
    public List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto) {
        validateQueryParams(commentQueryDto);
        CommentQueryCondition queryCondition = convertToQueryCondition(commentQueryDto);
        List<Comment> rootComments = commentDao.queryRootCommentsByArticleId(queryCondition);
        List<Long> rootCommentIds = rootComments.stream().map(Comment::getId).collect(Collectors.toList());
        List<Comment> childrenComments = commentDao.queryChildrenCommentsByRootIds(rootCommentIds);
        Set<Long> childrenCommentUserIds = new HashSet<>();
        childrenComments.stream().forEach(comment -> {
            if (comment.getUserId() != null) {
                childrenCommentUserIds.add(comment.getUserId());
            }
            if(comment.getReplyToUserId()!=null){
                childrenCommentUserIds.add(comment.getReplyToUserId());
            }
        });
        Set<Long> allCommentUserIds = new HashSet<>(childrenCommentUserIds);
        allCommentUserIds.addAll(rootCommentIds);
        Set<User> users = userDao.queryUserByIds(allCommentUserIds);
        List<CommentDto> childrenCommentDtos = childrenComments.stream().map(comment -> {
            return this.convertToChildrenCommentDto(comment, users);
        }).collect(Collectors.toList());

        List<CommentCounter> commentCounters = commentDao.queryCommentCountersByRootCommentIds(rootCommentIds);
//        LOGGER.debug("commentCounters:{}", commentCounters);
//        LOGGER.debug("rootComments:{}", rootComments);
//        LOGGER.debug("childrenCommentDtos:{}", childrenCommentDtos);
//        LOGGER.debug("childrenComments:{}", childrenComments);
//        LOGGER.debug("users:{}", users);
//        LOGGER.debug("rootCommentIds:{}", rootCommentIds);

        List<CommentDto> rootCommentDtos = rootComments.stream().map(rootComment -> {
            return this.convertToRootCommentDto(rootComment, users, childrenCommentDtos, commentCounters);
        }).collect(Collectors.toList());
        return rootCommentDtos;


    }

    private CommentDto convertToChildrenCommentDto(Comment childrenComment, Set<User> users) {
        CommentDto commentDto = new CommentDto();
        commentDto.setId(childrenComment.getId());
        commentDto.setContent(childrenComment.getContent());
        commentDto.setArticleId(childrenComment.getArticleId());
        commentDto.setUserId(childrenComment.getUserId());
        User user1 = users.stream().filter(user -> user.getId().equals(childrenComment.getUserId())).findFirst().orElse(new DeactivatedUser());

        commentDto.setUsername(user1.getUsername());
        commentDto.setUserAvatar(handleImage(user1.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
        commentDto.setParentId(childrenComment.getParentId());
        commentDto.setReplyToUserId(childrenComment.getReplyToUserId());
        User replyToUser = users.stream().filter(user -> user.getId().equals(childrenComment.getReplyToUserId())).findFirst().orElse(new DeactivatedUser());
        commentDto.setReplyToUsername(replyToUser.getUsername());
//        commentDto.setReplyToUserAvatar(handleImage(replyToUser.getAvatar(), ImagePath.USER_AVATAR_IMAGE));

        commentDto.setLikeCount(childrenComment.getLikeCount());
        commentDto.setRootId(childrenComment.getRootId());
        commentDto.setCreatedTime(DateUtil.format(childrenComment.getCreatedTime()));
        return commentDto;
    }

    private CommentDto convertToRootCommentDto(Comment rootComment, Set<User> users, List<CommentDto> childrenCommentDtos, List<CommentCounter> commentCounters) {
        CommentDto commentDto = new CommentDto();
        commentDto.setId(rootComment.getId());
        commentDto.setContent(rootComment.getContent());
        commentDto.setArticleId(rootComment.getArticleId());
        commentDto.setUserId(rootComment.getUserId());
        User user1 = users.stream().filter(user -> user.getId().equals(rootComment.getUserId())).findFirst().orElse(new DeactivatedUser());

        commentDto.setUsername(user1.getUsername());
        commentDto.setUserAvatar(handleImage(user1.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
        commentDto.setLikeCount(rootComment.getLikeCount());
        commentDto.setCreatedTime(DateUtil.format(rootComment.getCreatedTime()));
        List<CommentDto> list = childrenCommentDtos.stream().filter(comment -> comment.getRootId().equals(rootComment.getId())).collect(Collectors.toList());
        commentDto.setChildrens(list);
        commentCounters.stream().filter(commentCounter -> commentCounter.getRootCommentId().equals(rootComment.getId())).findFirst().ifPresent(commentCounter -> commentDto.setReplyCount(commentCounter.getChildrenCommentCount()));
        return commentDto;
    }


    public void buildeChildrens(CommentDto commentDto, List<CommentDto> allComments, List<CommentDto> childrensAll) {
        List<CommentDto> childrens = allComments.stream().filter(comment -> commentDto.getId().equals(comment.getParentId()))
                .collect(Collectors.toList());
        if (childrens.size() == 0) {
            commentDto.setChildrens(null);
            return;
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
//        commentDto.setParentId(comment.getParentId());
//        if (comment.getParentId() != null) {
//            User parentUser = userDao.getUserById(comment.getParentId());
//            if (parentUser != null) {
//                commentDto.setParentUsername(parentUser.getUsername());
//                commentDto.setParentAvatar(handleImage(parentUser.getAvatar(), ImagePath.USER_AVATAR_IMAGE));
//            } else {
//                commentDto.setParentUsername("该用户已被删除");
//                System.err.println("comment id:" + comment.getId() + "的parent id:" + comment.getParentId() + "不存在!!!");
//            }
//        }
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
        condition.setSize(Math.min((commentQueryDto.getPageSize() == 0 ? 10 : commentQueryDto.getPageSize()), 20));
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