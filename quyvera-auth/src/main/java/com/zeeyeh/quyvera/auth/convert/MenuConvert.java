package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.Menu;
import com.zeeyeh.quyvera.auth.dto.MenuCreateDto;
import com.zeeyeh.quyvera.auth.vo.MenuVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 菜单转换器接口
 * @author Qinloren
 * @date 2026/11/30 18:25
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MenuConvert {

    /**
     * 将菜单创建请求参数转换为菜单实体对象
     * @param dto 菜单创建请求参数
     * @return 菜单实体对象
     */
    Menu toEntity(MenuCreateDto dto);

    /**
     * 将菜单实体对象转换为视图对象
     * @param menu 菜单实体对象
     * @return 菜单视图对象
     */
    MenuVo toVo(Menu menu);

    /**
     * 将菜单实体列表转换为菜单视图对象
     * @param menus 菜单实体对象
     * @return 菜单视图对象
     */
    List<MenuVo> toVoList(List<Menu> menus);
}
