# Article 点赞功能并发问题 TODO

## 问题一：点赞状态检查与添加非原子操作

**位置：** `ArticleServiceImpl.java:191-199`

```java
public Integer like(Long userId, Long articleId) {
    if(redisUtil.isArticleLiked(userId,articleId)){  // 步骤1: 检查
        throw new UserException(ErrorCode.REPEAT_LIKE);
    }
    redisUtil.addArticleLike(userId,articleId);       // 步骤2: 添加
    Integer likeCount = redisUtil.incrementAndGet(...);
    ...
}
```

**位置：** `RedisUtil.java:129-135`

```java
public boolean addArticleLike(Long userId, Long articleId) {
    if (!redisTemplate.opsForSet().isMember(...)) {   // 又一次检查
        redisTemplate.opsForSet().add(...);            // 添加
        return true;
    }
    return false;
}
```

**并发场景：**
```
时间线    用户A                    用户B
T1      isMember() → false
T2                               isMember() → false
T3      add() 成功
T4                               add() 成功 (重复点赞!)
T5      incrementAndGet()
T6                               incrementAndGet() (计数多加1)
```

**结果：** 同一用户可重复点赞，点赞计数不准确。

**风险等级：** 🔴 高

---

## 问题二：取消点赞也有类似问题

**位置：** `ArticleServiceImpl.java:201-209`

```java
public Integer cancelLike(Long userId, Long articleId) {
    if(redisUtil.isArticleLiked(userId,articleId)){
        redisUtil.removeArticleLike(userId,articleId);
        ...
    }
    ...
}
```

**并发场景：** 用户可能重复取消点赞。

**风险等级：** 🔴 高

---

## 问题三：计数器操作非原子

**位置：** `RedisUtil.java:51-54`

```java
public Integer incrementAndGet(String key, Long articleId) {
    redisTemplate.opsForValue().increment(key + articleId);  // 操作1
    return (Integer) redisTemplate.opsForValue().get(key + articleId); // 操作2
}
```

两次 Redis 调用之间可能被其他操作打断，返回的计数值可能不准确。

**风险等级：** 🟡 中

---

## 问题四：`setDynamicData` 存在竞态条件

**位置：** `RedisUtil.java:27-46`

```java
if (redisTemplate.opsForValue().get(...) != null) {  // 检查
    int newLikeCount = (int) redisTemplate.opsForValue().get(...);
    redisTemplate.opsForValue().set(..., likeCount + newLikeCount); // 设置
}
```

这是一个典型的 check-then-act 模式，在并发环境下数据可能丢失。

**风险等级：** 🟡 中

---

## 总结

| 问题位置 | 问题描述 | 风险等级 |
|---------|---------|---------|
| `like()` 方法 | 检查+添加非原子，可重复点赞 | 🔴 高 |
| `cancelLike()` 方法 | 检查+移除非原子，可重复取消 | 🔴 高 |
| `incrementAndGet()` | increment 和 get 分开调用，计数值不准 | 🟡 中 |
| `setDynamicData()` | check-then-act 竞态，数据丢失 | 🟡 中 |

---

# 建议修复方案

应使用 **Lua 脚本** 保证原子性，与项目中 `RateLimiterAspect` 的做法类似：

```lua
-- 点赞 Lua 脚本示例
local likeSetKey = KEYS[1]
local likeCountKey = KEYS[2]
local userId = ARGV[1]

if redis.call('SISMEMBER', likeSetKey, userId) == 1 then
    return -1  -- 已点赞
end

redis.call('SADD', likeSetKey, userId)
local count = redis.call('INCR', likeCountKey)
return count
```

这样可以一次性完成：检查状态 → 添加点赞 → 增加计数，保证原子性。


## 修复方案（支持子评论分页加载）

核心需求

- 根评论分页查询
- 每个根评论默认显示前10条子评论
- 返回子评论总数，支持前端"加载更多"

实现方案

1. 修复 CommentServiceImpl.java

@Override
public List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto) {
// 1. 分页查询根评论
List<Comment> rootComments = commentDao.queryRootCommentsByArticleId(queryCondition);
List<Long> rootCommentIds = rootComments.stream().map(Comment::getId).collect(Collectors.toList());

     if (rootCommentIds.isEmpty()) {
         return Collections.emptyList();
     }

     // 2. 批量查询每个根评论的前10条子评论
     List<Comment> childrenComments = commentDao.queryChildrenByRootIdsWithLimit(rootCommentIds);

     // 3. 批量查询每个根评论的子评论总数
     List<CommentCounter> counters = commentDao.countChildrenByRootIds(rootCommentIds);

     // 4. 收集所有用户ID（根评论作者 + 子评论相关用户）
     Set<Long> userIds = new HashSet<>();
     rootComments.forEach(c -> userIds.add(c.getUserId()));
     childrenComments.forEach(c -> {
         userIds.add(c.getUserId());
         if (c.getReplyToUserId() != null) {
             userIds.add(c.getReplyToUserId());
         }
     });

     // 5. 批量查询用户
     Map<Long, User> userMap = userDao.queryUserByIds(userIds).stream()
         .collect(Collectors.toMap(User::getId, u -> u));

     // 6. 按rootId分组子评论
     Map<Long, List<CommentDto>> childrenMap = childrenComments.stream()
         .map(c -> convertToCommentDto(c, userMap))
         .collect(Collectors.groupingBy(CommentDto::getRootId));

     // 7. 组装结果
     return rootComments.stream().map(root -> {
         CommentDto dto = convertToCommentDto(root, userMap);
         dto.setChildrens(ListDto.of(
             childrenMap.getOrDefault(root.getId(), Collections.emptyList()),
             counters.stream().filter(c -> c.getRootCommentId().equals(root.getId()))
                 .findFirst().map(CommentCounter::getChildrenCommentCount).orElse(0)
         ));
         return dto;
     }).collect(Collectors.toList());
}

2. 新增 DAO 方法

// CommentDao.java
List<Comment> queryChildrenByRootIdsWithLimit(@Param("rootIds") List<Long> rootIds);
List<CommentCounter> countChildrenByRootIds(@Param("rootIds") List<Long> rootIds);

3. 新增 Mapper SQL（使用窗口函数实现每个root_id各取10条）

 <!-- MySQL 8.0+ 窗口函数实现每个根评论取前10条子评论 -->
 <select id="queryChildrenByRootIdsWithLimit" resultMap="CommentResultMap">
     SELECT * FROM (
         SELECT *, ROW_NUMBER() OVER (PARTITION BY root_id ORDER BY created_time ASC) as rn
         FROM comment
         WHERE root_id IN
         <foreach collection="rootIds" item="id" open="(" separator="," close=")">
             #{id}
         </foreach>
         AND status = 1
     ) t WHERE rn &lt;= 10
 </select>

 <!-- 批量统计子评论数量 -->
 <select id="queryCommentCountersByRootCommentIds" resultMap="CommentCounterResultMap">
     SELECT root_id as rootCommentId, COUNT(*) as childrenCommentCount
     FROM comment
     WHERE root_id IN
     <foreach collection="rootIds" item="id" open="(" separator="," close=")">
         #{id}
     </foreach>
     AND status = 1
     GROUP BY root_id
 </select>

4. 修复 convertToCommentDto

private CommentDto convertToCommentDto(Comment comment, Map<Long, User> userMap) {
CommentDto dto = new CommentDto();
dto.setId(comment.getId());
dto.setContent(comment.getContent());
dto.setRootId(comment.getRootId());  // 添加这行
dto.setReplyToUserId(comment.getReplyToUserId());
// ... 其他字段

     User user = userMap.getOrDefault(comment.getUserId(), new DeactivatedUser());
     dto.setUsername(user.getUsername());

     if (comment.getReplyToUserId() != null) {
         User replyToUser = userMap.getOrDefault(comment.getReplyToUserId(), new DeactivatedUser());
         dto.setReplyToUsername(replyToUser.getUsername());
     }
     return dto;
}

5. 修复 DeactivatedUser

@Data
public class DeactivatedUser extends User {
public DeactivatedUser() {
setUsername("已注销");
setAvatar("");
}
}

## 需要修改的文件

| 文件 | 修改内容 |
 |------|----------|
| `CommentServiceImpl.java` | 修复过滤逻辑、添加rootId设置、收集根评论用户ID |
| `CommentDao.java` | 添加 `@Param` 注解 |
| `CommentDao.xml` | 修复 foreach collection、移除全局LIMIT、补充字段 |
| `DeactivatedUser.java` | 修复字段名 name -> username |

## 验证方式
1. 启动项目，调用评论查询接口
2. 验证每个根评论只包含自己的子评论
3. 验证子评论数量限制为10条
4. 验证用户信息正确显示

```java
● 计划已更新为支持子评论分页加载的方案。主要改动：

  1. 使用窗口函数：MySQL 8.0+ 支持的 ROW_NUMBER() OVER (PARTITION BY root_id) 实现每个根评论各取前10条子评论
  2. 返回子评论总数：前端根据总数判断是否显示"加载更多"按钮
  3. 统一 DTO 转换方法：根评论和子评论使用同一个转换方法，避免重复代码
  4. 修复所有已发现的Bug
  ⎿  User rejected Claude's plan:
     ╭───────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────╮
     │ 评论查询逻辑优化计划                                                                                                                                          │
     │                                                                                                                                                               │
     │ Context                                                                                                                                                       │
     │                                                                                                                                                               │
     │ 用户希望优化 CommentServiceImpl.queryRootCommentsByArticleId 方法的评论查询逻辑。该方法已经采用了批量查询的思路，但存在多个实现错误，导致功能异常和性能问题。 │
     │                                                                                                                                                               │
     │ 问题分析                                                                                                                                                      │
     │                                                                                                                                                               │
     │ 1. 严重Bug：过滤结果未使用（第153行）                                                                                                                         │
     │                                                                                                                                                               │
     │ // 当前代码                                                                                                                                                   │
     │ childrenCommentDtos.stream().filter(comment -> comment.getRootId().equals(rootComment.getId())).collect(Collectors.toList());                                 │
     │ commentDto.setChildrens(childrenCommentDtos); // 直接使用了全部数据！                                                                                         │
     │ 问题：过滤后的结果没有赋值给变量，导致每个根评论都包含所有子评论，而不是只包含自己的子评论。                                                                  │
     │                                                                                                                                                               │
     │ 2. NPE风险：CommentDto.rootId 未设置                                                                                                                          │
     │                                                                                                                                                               │
     │ convertToChildrenCommentDto 方法没有设置 rootId 字段，第153行调用 comment.getRootId() 会返回 null，导致过滤失效或 NPE。                                       │
     │                                                                                                                                                               │
     │ 3. 用户数据不完整：根评论用户未查询                                                                                                                           │
     │                                                                                                                                                               │
     │ Set<Long> childrenCommentUserIds = new HashSet<>();                                                                                                           │
     │ childrenComments.stream().forEach(comment -> {                                                                                                                │
     │     childrenCommentUserIds.add(comment.getUserId());                                                                                                          │
     │     childrenCommentUserIds.add(comment.getReplyToUserId());                                                                                                   │
     │ });                                                                                                                                                           │
     │ 问题：只收集了子评论相关的用户ID，根评论作者的用户信息没有查询，convertToRootCommentDto 中会匹配失败。                                                        │
     │                                                                                                                                                               │
     │ 4. null值污染用户ID集合                                                                                                                                       │
     │                                                                                                                                                               │
     │ comment.getReplyToUserId() 可能为 null，会污染 childrenCommentUserIds 集合。                                                                                  │
     │                                                                                                                                                               │
     │ 5. MyBatis参数不匹配（CommentDao.xml 第106行）                                                                                                                │
     │                                                                                                                                                               │
     │ <foreach collection="ids" item="id" ...>                                                                                                                      │
     │ DAO方法参数是 List<Long>，MyBatis 默认使用 list 作为 key，应该是 collection="list" 或在 DAO 方法中添加 @Param("ids")。                                        │
     │                                                                                                                                                               │
     │ 6. LIMIT 逻辑错误（CommentDao.xml 第111行）                                                                                                                   │
     │                                                                                                                                                               │
     │ LIMIT 0,10                                                                                                                                                    │
     │ 问题：全局 LIMIT 10，而不是每个根评论各自限制10条子评论。当前实现无法实现"每个根评论最多显示10条子评论"的需求。                                               │
     │                                                                                                                                                               │
     │ 7. ResultMap 字段缺失（CommentDao.xml 第51-52行）                                                                                                             │
     │                                                                                                                                                               │
     │ queryRootCommentsByArticleId 的 SELECT 语句缺少 like_count 字段。                                                                                             │
     │                                                                                                                                                               │
     │ 8. DeactivatedUser 字段不匹配                                                                                                                                 │
     │                                                                                                                                                               │
     │ private String name="已注销"; // 应该是 username                                                                                                              │
     │ DeactivatedUser 设置的是 name 字段，但 User 父类使用的是 username 字段，会导致显示为 null。                                                                   │
     │                                                                                                                                                               │
     │ 修复方案（支持子评论分页加载）                                                                                                                                │
     │                                                                                                                                                               │
     │ 核心需求                                                                                                                                                      │
     │                                                                                                                                                               │
     │ - 根评论分页查询                                                                                                                                              │
     │ - 每个根评论默认显示前10条子评论                                                                                                                              │
     │ - 返回子评论总数，支持前端"加载更多"                                                                                                                          │
     │                                                                                                                                                               │
     │ 实现方案                                                                                                                                                      │
     │                                                                                                                                                               │
     │ 1. 修复 CommentServiceImpl.java                                                                                                                               │
     │                                                                                                                                                               │
     │ @Override                                                                                                                                                     │
     │ public List<CommentDto> queryRootCommentsByArticleId(CommentQueryDto commentQueryDto) {                                                                       │
     │     // 1. 分页查询根评论                                                                                                                                      │
     │     List<Comment> rootComments = commentDao.queryRootCommentsByArticleId(queryCondition);                                                                     │
     │     List<Long> rootCommentIds = rootComments.stream().map(Comment::getId).collect(Collectors.toList());                                                       │
     │                                                                                                                                                               │
     │     if (rootCommentIds.isEmpty()) {                                                                                                                           │
     │         return Collections.emptyList();                                                                                                                       │
     │     }                                                                                                                                                         │
     │                                                                                                                                                               │
     │     // 2. 批量查询每个根评论的前10条子评论                                                                                                                    │
     │     List<Comment> childrenComments = commentDao.queryChildrenByRootIdsWithLimit(rootCommentIds);                                                              │
     │                                                                                                                                                               │
     │     // 3. 批量查询每个根评论的子评论总数                                                                                                                      │
     │     List<CommentCounter> counters = commentDao.countChildrenByRootIds(rootCommentIds);                                                                        │
     │                                                                                                                                                               │
     │     // 4. 收集所有用户ID（根评论作者 + 子评论相关用户）                                                                                                       │
     │     Set<Long> userIds = new HashSet<>();                                                                                                                      │
     │     rootComments.forEach(c -> userIds.add(c.getUserId()));                                                                                                    │
     │     childrenComments.forEach(c -> {                                                                                                                           │
     │         userIds.add(c.getUserId());                                                                                                                           │
     │         if (c.getReplyToUserId() != null) {                                                                                                                   │
     │             userIds.add(c.getReplyToUserId());                                                                                                                │
     │         }                                                                                                                                                     │
     │     });                                                                                                                                                       │
     │                                                                                                                                                               │
     │     // 5. 批量查询用户                                                                                                                                        │
     │     Map<Long, User> userMap = userDao.queryUserByIds(userIds).stream()                                                                                        │
     │         .collect(Collectors.toMap(User::getId, u -> u));                                                                                                      │
     │                                                                                                                                                               │
     │     // 6. 按rootId分组子评论                                                                                                                                  │
     │     Map<Long, List<CommentDto>> childrenMap = childrenComments.stream()                                                                                       │
     │         .map(c -> convertToCommentDto(c, userMap))                                                                                                            │
     │         .collect(Collectors.groupingBy(CommentDto::getRootId));                                                                                               │
     │                                                                                                                                                               │
     │     // 7. 组装结果                                                                                                                                            │
     │     return rootComments.stream().map(root -> {                                                                                                                │
     │         CommentDto dto = convertToCommentDto(root, userMap);                                                                                                  │
     │         dto.setChildrens(ListDto.of(                                                                                                                          │
     │             childrenMap.getOrDefault(root.getId(), Collections.emptyList()),                                                                                  │
     │             counters.stream().filter(c -> c.getRootCommentId().equals(root.getId()))                                                                          │
     │                 .findFirst().map(CommentCounter::getChildrenCommentCount).orElse(0)                                                                           │
     │         ));                                                                                                                                                   │
     │         return dto;                                                                                                                                           │
     │     }).collect(Collectors.toList());                                                                                                                          │
     │ }                                                                                                                                                             │
     │                                                                                                                                                               │
     │ 2. 新增 DAO 方法                                                                                                                                              │
     │                                                                                                                                                               │
     │ // CommentDao.java                                                                                                                                            │
     │ List<Comment> queryChildrenByRootIdsWithLimit(@Param("rootIds") List<Long> rootIds);                                                                          │
     │ List<CommentCounter> countChildrenByRootIds(@Param("rootIds") List<Long> rootIds);                                                                            │
     │                                                                                                                                                               │
     │ 3. 新增 Mapper SQL（使用窗口函数实现每个root_id各取10条）                                                                                                     │
     │                                                                                                                                                               │
     │ <!-- MySQL 8.0+ 窗口函数实现每个根评论取前10条子评论 -->                                                                                                      │
     │ <select id="queryChildrenByRootIdsWithLimit" resultMap="CommentResultMap">                                                                                    │
     │     SELECT * FROM (                                                                                                                                           │
     │         SELECT *, ROW_NUMBER() OVER (PARTITION BY root_id ORDER BY created_time ASC) as rn                                                                    │
     │         FROM comment                                                                                                                                          │
     │         WHERE root_id IN                                                                                                                                      │
     │         <foreach collection="rootIds" item="id" open="(" separator="," close=")">                                                                             │
     │             #{id}                                                                                                                                             │
     │         </foreach>                                                                                                                                            │
     │         AND status = 1                                                                                                                                        │
     │     ) t WHERE rn &lt;= 10                                                                                                                                     │
     │ </select>                                                                                                                                                     │
     │                                                                                                                                                               │
     │ <!-- 批量统计子评论数量 -->                                                                                                                                   │
     │ <select id="queryCommentCountersByRootCommentIds" resultMap="CommentCounterResultMap">                                                                        │
     │     SELECT root_id as rootCommentId, COUNT(*) as childrenCommentCount                                                                                         │
     │     FROM comment                                                                                                                                              │
     │     WHERE root_id IN                                                                                                                                          │
     │     <foreach collection="rootIds" item="id" open="(" separator="," close=")">                                                                                 │
     │         #{id}                                                                                                                                                 │
     │     </foreach>                                                                                                                                                │
     │     AND status = 1                                                                                                                                            │
     │     GROUP BY root_id                                                                                                                                          │
     │ </select>                                                                                                                                                     │
     │                                                                                                                                                               │
     │ 4. 修复 convertToCommentDto                                                                                                                                   │
     │                                                                                                                                                               │
     │ private CommentDto convertToCommentDto(Comment comment, Map<Long, User> userMap) {                                                                            │
     │     CommentDto dto = new CommentDto();                                                                                                                        │
     │     dto.setId(comment.getId());                                                                                                                               │
     │     dto.setContent(comment.getContent());                                                                                                                     │
     │     dto.setRootId(comment.getRootId());  // 添加这行                                                                                                          │
     │     dto.setReplyToUserId(comment.getReplyToUserId());                                                                                                         │
     │     // ... 其他字段                                                                                                                                           │
     │                                                                                                                                                               │
     │     User user = userMap.getOrDefault(comment.getUserId(), new DeactivatedUser());                                                                             │
     │     dto.setUsername(user.getUsername());                                                                                                                      │
     │                                                                                                                                                               │
     │     if (comment.getReplyToUserId() != null) {                                                                                                                 │
     │         User replyToUser = userMap.getOrDefault(comment.getReplyToUserId(), new DeactivatedUser());                                                           │
     │         dto.setReplyToUsername(replyToUser.getUsername());                                                                                                    │
     │     }                                                                                                                                                         │
     │     return dto;                                                                                                                                               │
     │ }                                                                                                                                                             │
     │                                                                                                                                                               │
     │ 5. 修复 DeactivatedUser                                                                                                                                       │
     │                                                                                                                                                               │
     │ @Data                                                                                                                                                         │
     │ public class DeactivatedUser extends User {                                                                                                                   │
     │     public DeactivatedUser() {                                                                                                                                │
     │         setUsername("已注销");                                                                                                                                │
     │         setAvatar("");                                                                                                                                        │
     │     }                                                                                                                                                         │
     │ }                                                                                                                                                             │
     │                                                                                                                                                               │
     │ ## 需要修改的文件                                                                                                                                             │
     │                                                                                                                                                               │
     │ | 文件 | 修改内容 |                                                                                                                                           │
     │ |------|----------|                                                                                                                                           │
     │ | `CommentServiceImpl.java` | 修复过滤逻辑、添加rootId设置、收集根评论用户ID |                                                                                │
     │ | `CommentDao.java` | 添加 `@Param` 注解 |                                                                                                                    │
     │ | `CommentDao.xml` | 修复 foreach collection、移除全局LIMIT、补充字段 |                                                                                       │
     │ | `DeactivatedUser.java` | 修复字段名 name -> username |                                                                                                      │
     │                                                                                                                                                               │
     │ ## 验证方式                                                                                                                                                   │
     │ 1. 启动项目，调用评论查询接口                                                                                                                                 │
     │ 2. 验证每个根评论只包含自己的子评论                                                                                                                           │
     │ 3. 验证子评论数量限制为10条                                                                                                                                   │
     │ 4. 验证用户信息正确显示                                                                                                                                       │
     ╰───────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────╯

```