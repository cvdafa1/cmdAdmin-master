package com.cmdadmin.system.service;

import com.cmdadmin.system.entity.SysPost;
import com.cmdadmin.system.entity.SysUserPost;
import com.cmdadmin.system.repository.SysPostRepository;
import com.cmdadmin.system.repository.SysUserPostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.criteria.Predicate;

/**
 * 岗位业务逻辑层
 * 实现岗位相关的业务功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Service
public class SysPostService {

    @Autowired
    private SysPostRepository sysPostRepository;

    @Autowired
    private SysUserPostRepository sysUserPostRepository;

    /**
     * 根据岗位ID获取岗位信息
     *
     * @param postId 岗位ID
     * @return 岗位对象
     */
    public SysPost getPostById(String postId) {
        return sysPostRepository.findById(postId).orElse(null);
    }

    /**
     * 根据用户ID获取岗位列表
     *
     * @param userId 用户ID
     * @return 岗位列表
     */
    public List<SysPost> getPostsByUserId(String userId) {
        return sysPostRepository.findPostsByUserId(userId);
    }

    /**
     * 获取所有岗位列表
     *
     * @return 岗位列表
     */
    public List<SysPost> getAllPosts() {
        return sysPostRepository.findByStatusAndDelFlag("0", "0");
    }

    /**
     * 获取岗位列表（分页）
     *
     * @param pageable 分页参数
     * @param postName 岗位名称搜索条件
     * @param postCode 岗位编码搜索条件
     * @param status 状态搜索条件
     * @return 分页岗位列表
     */
    public Page<SysPost> getPostsPage(Pageable pageable, String postName, String postCode, String status) {
        // 构建查询条件
        Specification<SysPost> spec = (root, query, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            
            // 岗位名称搜索
            if (postName != null && !postName.isEmpty()) {
                predicates.add(cb.like(root.get("postName"), "%" + postName + "%"));
            }
            
            // 岗位编码搜索
            if (postCode != null && !postCode.isEmpty()) {
                predicates.add(cb.like(root.get("postCode"), "%" + postCode + "%"));
            }
            
            // 状态搜索
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            // 只查询未删除的岗位
            predicates.add(cb.equal(root.get("delFlag"), "0"));
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return sysPostRepository.findAll(spec, pageable);
    }

    /**
     * 保存岗位信息
     * 对于修改操作，只更新非null的字段
     *
     * @param post 岗位对象
     * @return 保存后的岗位对象
     */
    public SysPost savePost(SysPost post) {
        // 对于修改操作，只更新非null的字段
        SysPost postToSave = sysPostRepository.findById(post.getId())
            .map(existingPost -> {
                // 使用 Optional 和方法引用来简化字段更新
                Optional.ofNullable(post.getPostName())
                    .filter(name -> !name.isEmpty())
                    .ifPresent(existingPost::setPostName);
                
                Optional.ofNullable(post.getPostCode())
                    .filter(code -> !code.isEmpty())
                    .ifPresent(existingPost::setPostCode);
                
                Optional.ofNullable(post.getPostSort())
                    .ifPresent(existingPost::setPostSort);
                
                Optional.ofNullable(post.getStatus())
                    .filter(status -> !status.isEmpty())
                    .ifPresent(existingPost::setStatus);
                
                return existingPost;
            })
            .orElse(post); // 对于新增操作，直接使用传入的对象
        
        // 保存岗位对象
        return sysPostRepository.save(postToSave);
    }

    /**
     * 删除岗位信息
     *
     * @param postId 岗位ID
     */
    public void deletePost(String postId) {
        sysPostRepository.deleteById(postId);
    }

    /**
     * 根据岗位名称获取岗位信息
     *
     * @param postName 岗位名称
     * @return 岗位对象
     */
    public SysPost getPostByPostName(String postName) {
        return sysPostRepository.findByPostName(postName);
    }

    /**
     * 根据岗位编码获取岗位信息
     *
     * @param postCode 岗位编码
     * @return 岗位对象
     */
    public SysPost getPostByPostCode(String postCode) {
        return sysPostRepository.findByPostCode(postCode);
    }

    /**
     * 获取用户岗位
     * 用于用户岗位分配页面
     *
     * @param userId 用户ID
     * @return 岗位ID列表
     */
    public List<String> getPostIdsByUserId(String userId) {
        List<SysUserPost> userPosts = sysUserPostRepository.findByUserId(userId);
        return userPosts.stream()
            .map(SysUserPost::getPostId)
            .toList();
    }

    /**
     * 分配用户岗位
     * 用于用户岗位分配
     *
     * @param userId 用户ID
     * @param postIds 岗位ID列表
     */
    @Transactional
    public void assignUserPost(String userId, List<String> postIds) {
        // 删除旧的用户岗位关联
        sysUserPostRepository.deleteByUserId(userId);

        // 添加新的用户岗位关联
        if (postIds != null && !postIds.isEmpty()) {
            for (String postId : postIds) {
                SysUserPost userPost = new SysUserPost();
                userPost.setId(UUID.randomUUID().toString());
                userPost.setUserId(userId);
                userPost.setPostId(postId);
                sysUserPostRepository.save(userPost);
            }
        }
    }

    /**
     * 更新岗位状态
     * 使用原生SQL更新，避免加载整个实体对象
     *
     * @param postId 岗位ID
     * @param status 岗位状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePostStatus(String postId, String status) {
        sysPostRepository.updateStatusById(postId, status);
    }

}
