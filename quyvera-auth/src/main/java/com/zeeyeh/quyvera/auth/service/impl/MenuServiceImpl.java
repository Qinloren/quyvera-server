package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.MenuConvert;
import com.zeeyeh.quyvera.auth.domain.Menu;
import com.zeeyeh.quyvera.auth.dto.MenuCreateDto;
import com.zeeyeh.quyvera.auth.dto.MenuPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.MenuUpdateDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.service.MenuService;
import com.zeeyeh.quyvera.auth.mapper.MenuMapper;
import com.zeeyeh.quyvera.auth.vo.MenuVo;
import com.zeeyeh.quyvera.auth.vo.PermissionVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.exception.BusinessExceptions;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 菜单业务接口实现
* @author Qinloren
* @date 2026-11-30 12:08:59
*/
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    private final MenuConvert menuConvert;
    private final Snowflake snowflake;

    public MenuServiceImpl(MenuConvert menuConvert, Snowflake snowflake) {
        this.menuConvert = menuConvert;
        this.snowflake = snowflake;
    }

    @PluginApi(value = "menu.createMenu", params = {"dto"})
    @Override
    public MenuVo createMenu(MenuCreateDto dto) {
        Menu menu = menuConvert.toEntity(dto);
        menu.setId(snowflake.nextId());
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        try {
            this.save(menu);
        } catch (DuplicateKeyException e) {
            throw new BusinessExceptions(AuthErrorCode.MENU_ALREADY_EXIST);
        }
        return menuConvert.toVo(menu);
    }

    @PluginApi(value = "menu.updateMenu", params = {"dto"})
    @Override
    public MenuVo updateMenu(Long menuId, MenuUpdateDto dto) {
        Menu menu = this.getById(menuId);
        BusinessAsserts.check(menu == null, AuthErrorCode.MENU_NOT_EXIST);
        boolean updated = this.lambdaUpdate()
                .set(dto.getParentId() != null, Menu::getParentId, dto.getParentId())
                .set(StringUtils.isNotBlank(dto.getMenuName()), Menu::getMenuName, dto.getMenuName())
                .set(dto.getMenuType() != null, Menu::getMenuType, dto.getMenuType())
                .set(StringUtils.isNotBlank(dto.getRoutePath()), Menu::getRoutePath, dto.getRoutePath())
                .set(StringUtils.isNotBlank(dto.getComponent()), Menu::getComponent, dto.getComponent())
                .set(StringUtils.isNotBlank(dto.getRouteName()), Menu::getRouteName, dto.getRouteName())
                .set(StringUtils.isNotBlank(dto.getIcon()), Menu::getIcon, dto.getIcon())
                .set(dto.getOrder() != null, Menu::getOrder, dto.getOrder())
                .set(dto.getVisible() != null, Menu::getVisible, dto.getVisible())
                .set(dto.getStatus() != null, Menu::getStatus, dto.getStatus())
                .set(dto.getKeepAlive() != null, Menu::getKeepAlive, dto.getKeepAlive())
                .set(StringUtils.isNotBlank(dto.getRedirect()), Menu::getRedirect, dto.getRedirect())
                .eq(dto.getPermissionId() != null, Menu::getPermissionId, dto.getPermissionId())
                .eq(Menu::getId, menu.getId())
                .update();
        BusinessAsserts.check(!updated, AuthErrorCode.MENU_UPDATE_FAILED);
        menu = this.getById(menuId);
        return menuConvert.toVo(menu);
    }

    @PluginApi(value = "menu.deleteMenu", params = {"dto"})
    @Override
    public void deleteMenu(Long menuId) {
        Menu menu = this.getById(menuId);
        BusinessAsserts.check(menu == null, AuthErrorCode.MENU_NOT_EXIST);
        boolean removed = this.removeById(menuId);
        BusinessAsserts.check(!removed, AuthErrorCode.MENU_DELETE_FAILED);
    }

    @PluginApi(value = "menu.getMenuById", params = {"dto"})
    @Override
    public MenuVo getMenuById(Long menuId) {
        Menu menu = this.getById(menuId);
        BusinessAsserts.check(menu == null, AuthErrorCode.MENU_NOT_EXIST);
        return menuConvert.toVo(menu);
    }

    @PluginApi(value = "menu.getMenuByName", params = {"dto"})
    @Override
    public MenuVo getMenuByName(String menuName) {
        Menu menu = this.lambdaQuery()
                .eq(Menu::getMenuName, menuName)
                .one();
        BusinessAsserts.check(menu == null, AuthErrorCode.MENU_NOT_EXIST);
        return menuConvert.toVo(menu);
    }

    @PluginApi(value = "menu.pageQuery", params = {"dto"})
    @Override
    public PageResult<MenuVo> pageQuery(MenuPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<Menu> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<Menu> menuPage = this.lambdaQuery()
                .eq(dto.getId() != null, Menu::getId, dto.getId())
                .eq(dto.getParentId() != null, Menu::getParentId, dto.getParentId())
                .like(StringUtils.isNotBlank(dto.getMenuName()), Menu::getMenuName, dto.getMenuName())
                .eq(dto.getMenuType() != null, Menu::getMenuType, dto.getMenuType())
                .like(StringUtils.isNotBlank(dto.getRoutePath()), Menu::getRoutePath, dto.getRoutePath())
                .like(StringUtils.isNotBlank(dto.getComponent()), Menu::getComponent, dto.getComponent())
                .like(StringUtils.isNotBlank(dto.getRouteName()), Menu::getRouteName, dto.getRouteName())
                .like(StringUtils.isNotBlank(dto.getIcon()), Menu::getIcon, dto.getIcon())
                .eq(dto.getOrder() != null, Menu::getOrder, dto.getOrder())
                .eq(dto.getVisible() != null, Menu::getVisible, dto.getVisible())
                .eq(dto.getStatus() != null, Menu::getStatus, dto.getStatus())
                .eq(dto.getKeepAlive() != null, Menu::getKeepAlive, dto.getKeepAlive())
                .like(StringUtils.isNotBlank(dto.getRedirect()), Menu::getRedirect, dto.getRedirect())
                .eq(dto.getPermissionId() != null, Menu::getPermissionId, dto.getPermissionId())
                .ge(dto.getCreateTimeStart() != null, Menu::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, Menu::getCreateTime, dto.getCreateTimeEnd())
                .ge(dto.getUpdateTimeStart() != null, Menu::getUpdateTime, dto.getUpdateTimeStart())
                .le(dto.getUpdateTimeEnd() != null, Menu::getUpdateTime, dto.getUpdateTimeEnd())
                .page(page);
        List<Menu> list = menuPage.getRecords();
        List<MenuVo> result = menuConvert.toVoList(list);
        return new PageResult<>(
                result,
                menuPage.getCurrent(),
                menuPage.getSize(),
                menuPage.getTotal(),
                menuPage.getPages(),
                menuPage.getCurrent() == 0,
                menuPage.getCurrent() == menuPage.getTotal(),
                menuPage.hasPrevious(),
                menuPage.hasNext()
        );
    }

    @PluginApi(value = "menu.pageQueryTree", params = {"dto"})
    @Override
    public List<MenuVo> pageQueryTree(MenuPageQueryDto dto) {
        PageResult<MenuVo> pageResult = this.pageQuery(dto);
        List<MenuVo> list = pageResult.getResults();
        return buildMenuTree(list);
    }

    /**
     * 构建菜单树
     * @param menus 菜单列表
     * @return 菜单树列表
     */
    private List<MenuVo> buildMenuTree(List<MenuVo> menus) {
        Map<Long, MenuVo> menuMap = menus.stream()
                .peek(menu -> menu.setChildren(new ArrayList<>()))
                .collect(Collectors.toMap(MenuVo::getId, Function.identity()));
        List<MenuVo> tree = new ArrayList<>();
        for (MenuVo menu : menus) {
            Long parentId = menu.getParentId();
            if (parentId == null || parentId == 0L) {
                tree.add(menu);
                continue;
            }
            MenuVo parent = menuMap.get(parentId);
            if (parent != null) {
                parent.getChildren().add(menu);
            }
        }
        return tree;
    }

    @Override
    public List<MenuVo> listMenusByRoleIds(Collection<Long> roleIds) {
        return List.of();
    }
}




