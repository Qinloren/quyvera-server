package com.zeeyeh.quyvera.auth.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.zeeyeh.quyvera.auth.domain.Menu;
import com.zeeyeh.quyvera.auth.dto.MenuCreateDto;
import com.zeeyeh.quyvera.auth.dto.MenuPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.MenuUpdateDto;
import com.zeeyeh.quyvera.auth.vo.MenuVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;

import java.util.Collection;
import java.util.List;

/**
 * 菜单业务接口
 * @author Qinloren
 * @date 2026-11-30 12:08:59
 */
public interface MenuService extends IService<Menu> {

    /**
     * 创建菜单
     * @param dto 菜单创建请求参数
     * @return 菜单信息
     */
    MenuVo createMenu(MenuCreateDto dto);

    /**
     * 更新菜单
     * @param menuId 菜单Id
     * @param dto 菜单更新参数
     * @return 菜单信息
     */
    MenuVo updateMenu(Long menuId, MenuUpdateDto dto);

    /**
     * 删除菜单
     * @param menuId 菜单Id
     */
    void deleteMenu(Long menuId);

    /**
     * 获取菜单信息
     * @param menuId 菜单Id
     * @return 菜单信息
     */
    MenuVo getMenuById(Long menuId);

    /**
     * 获取菜单信息
     * @param menuName 菜单名称
     * @return 菜单信息
     */
    MenuVo getMenuByName(String menuName);

    /**
     * 菜单分页查询
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    PageResult<MenuVo> pageQuery(MenuPageQueryDto dto);

    /**
     * 菜单树分页查询
     * @param dto 分页查询参数
     * @return 分页查询结果
     */
    List<MenuVo> pageQueryTree(MenuPageQueryDto dto);

    /**
     * 批量根据角色Id获取菜单列表
     * @param roleIds 角色Id列表
     * @return 菜单列表
     */
    List<MenuVo> listMenusByRoleIds(Collection<Long> roleIds);
}
