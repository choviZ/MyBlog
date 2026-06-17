package com.vv.blog.category.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vv.blog.category.dao.entity.CategoryDO;
import com.vv.blog.category.dao.mapper.CategoryMapper;
import com.vv.blog.category.dto.req.CategoryCreateReqDTO;
import com.vv.blog.category.dto.resp.CategoryListItemRespDTO;
import com.vv.blog.category.dto.resp.CategoryTreeRespDTO;
import com.vv.blog.category.service.CategoryService;
import com.vv.blog.exception.BaseErrorCode;
import com.vv.blog.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public Long create(CategoryCreateReqDTO req) {
        validateParentId(req.getParentId(), null);
        validateNameDuplicate(req.getName(), req.getParentId(), null);
        CategoryDO category = new CategoryDO();
        BeanUtil.copyProperties(req, category);
        categoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public void update(Long id, CategoryCreateReqDTO req) {
        CategoryDO category = categoryMapper.selectById(id);
        if (category == null) {
            throw new ServiceException(BaseErrorCode.CATEGORY_NOT_FOUND);
        }
        validateParentId(req.getParentId(), id);
        validateNameDuplicate(req.getName(), req.getParentId(), id);
        categoryMapper.update(null, new LambdaUpdateWrapper<CategoryDO>()
                .eq(CategoryDO::getId, id)
                .set(CategoryDO::getName, req.getName())
                .set(CategoryDO::getParentId, req.getParentId())
                .set(CategoryDO::getSortOrder, req.getSortOrder()));
    }

    @Override
    public void delete(Long id) {
        CategoryDO category = categoryMapper.selectById(id);
        if (category == null) {
            throw new ServiceException(BaseErrorCode.CATEGORY_NOT_FOUND);
        }
        Long childCount = categoryMapper.selectCount(new LambdaQueryWrapper<CategoryDO>()
                .eq(CategoryDO::getParentId, id));
        if (childCount > 0) {
            throw new ServiceException(BaseErrorCode.CATEGORY_HAS_CHILDREN);
        }
        categoryMapper.deleteById(id);
    }

    @Override
    public List<CategoryTreeRespDTO> tree() {
        List<CategoryDO> all = categoryMapper.selectList(new LambdaQueryWrapper<CategoryDO>()
                .orderByAsc(CategoryDO::getSortOrder));
        List<CategoryTreeRespDTO> dtoList = all.stream()
                .map(c -> BeanUtil.copyProperties(c, CategoryTreeRespDTO.class))
                .collect(Collectors.toList());
        return buildTree(dtoList);
    }

    @Override
    public List<CategoryListItemRespDTO> list() {
        List<CategoryDO> all = categoryMapper.selectList(new LambdaQueryWrapper<CategoryDO>()
                .orderByAsc(CategoryDO::getSortOrder));
        return all.stream()
                .map(c -> BeanUtil.copyProperties(c, CategoryListItemRespDTO.class))
                .collect(Collectors.toList());
    }

    private List<CategoryTreeRespDTO> buildTree(List<CategoryTreeRespDTO> dtoList) {
        Map<Long, List<CategoryTreeRespDTO>> grouped = dtoList.stream()
                .collect(Collectors.groupingBy(CategoryTreeRespDTO::getParentId));
        dtoList.forEach(dto -> dto.setChildren(grouped.getOrDefault(dto.getId(), new ArrayList<>())));
        return grouped.getOrDefault(0L, new ArrayList<>());
    }

    private void validateParentId(Long parentId, Long selfId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (parentId.equals(selfId)) {
            throw new ServiceException(BaseErrorCode.CATEGORY_NOT_FOUND);
        }
        CategoryDO parent = categoryMapper.selectById(parentId);
        if (parent == null) {
            throw new ServiceException(BaseErrorCode.CATEGORY_NOT_FOUND);
        }
    }

    private void validateNameDuplicate(String name, Long parentId, Long excludeId) {
        LambdaQueryWrapper<CategoryDO> qw = new LambdaQueryWrapper<CategoryDO>()
                .eq(CategoryDO::getName, name)
                .eq(CategoryDO::getParentId, parentId == null ? 0L : parentId);
        if (excludeId != null) {
            qw.ne(CategoryDO::getId, excludeId);
        }
        if (categoryMapper.selectCount(qw) > 0) {
            throw new ServiceException(BaseErrorCode.CATEGORY_NAME_DUPLICATE);
        }
    }
}
