package com.zeeyeh.quyvera.auth.controller;

import com.zeeyeh.quyvera.auth.dto.MenuCreateDto;
import com.zeeyeh.quyvera.auth.dto.MenuPageQueryDto;
import com.zeeyeh.quyvera.auth.dto.MenuUpdateDto;
import com.zeeyeh.quyvera.auth.service.MenuService;
import com.zeeyeh.quyvera.auth.vo.MenuVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginEvent;
import com.zeeyeh.quyvera.common.plugin.annotations.PluginParam;
import com.zeeyeh.quyvera.plugin.sdk.event.menu.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Qinloren
 * @date 2026/11/30 19:31
 */
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 创建菜单
     * @param dto 菜单创建参数
     * @return 菜单参数
     */
    @PostMapping("/create")
    @ResponseBody
    @PluginEvent(MenuCreatePreEvent.class)
    @PluginEvent(value = MenuCreatePostEvent.class, phase = PluginEvent.Phase.POST)
    public MenuVo create(MenuCreateDto dto) {
        return menuService.createMenu(dto);
    }

    /**
     * 更新菜单
     * @param menuId 菜单Id
     * @param dto 菜单更新参数
     * @return 菜单信息
     */
    @PostMapping("/update/{menuId}")
    @ResponseBody
    @PluginEvent(value = MenuUpdatePreEvent.class, params = {
            @PluginParam(name = "menuId", mode = PluginParam.Mode.PROPERTY),
            @PluginParam(name = "dto", mode = PluginParam.Mode.BEAN)
    })
    @PluginEvent(value = MenuUpdatePostEvent.class, phase = PluginEvent.Phase.POST)
    public MenuVo update(@PathVariable("menuId") Long menuId, @RequestBody MenuUpdateDto dto) {
        return menuService.updateMenu(menuId, dto);
    }

    /**
     * 删除菜单
     * @param menuId 菜单Id
     */
    @PostMapping("/delete")
    @PluginEvent(MenuDeletePreEvent.class)
    @PluginEvent(value = MenuDeletePostEvent.class, phase = PluginEvent.Phase.POST)
    public void delete(Long menuId) {
        menuService.deleteMenu(menuId);
    }

    /**
     * 查询菜单详情
     * @param key 查询键
     * @return 菜单详情
     */
    @GetMapping("/detal/{key}")
    @ResponseBody
    @PluginEvent(MenuFindDetailPreEvent.class)
    @PluginEvent(value = MenuFindDetailPostEvent.class, phase = PluginEvent.Phase.POST)
    public MenuVo detail(@PathVariable("key") String key) {
        if (StringUtils.isNumeric(key)) {
            return menuService.getMenuById(Long.parseLong(key));
        }
        return menuService.getMenuByName(key);
    }

    /**
     * 菜单搜索
     * @param dto 分页查询参数
     * @return 分页结果
     */
    @GetMapping("/search")
    @ResponseBody
    @PluginEvent(MenuSearchPreEvent.class)
    @PluginEvent(value = MenuSearchPostEvent.class, phase = PluginEvent.Phase.POST)
    public PageResult<MenuVo> search(MenuPageQueryDto dto) {
        return menuService.pageQuery(dto);
    }

    /**
     * 菜单树搜索
     * @param dto 分页查询条件
     * @return 分页结果
     */
    @GetMapping("/search/tree")
    @ResponseBody
    @PluginEvent(MenuSearchTreePreEvent.class)
    @PluginEvent(value = MenuSearchTreePostEvent.class, phase = PluginEvent.Phase.POST)
    public List<MenuVo> searchTree(MenuPageQueryDto dto) {
        return menuService.pageQueryTree(dto);
    }
}
