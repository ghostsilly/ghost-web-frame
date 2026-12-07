package com.ghost.frame.modules.menu.controller;

import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.menu.dto.MenuBindingApiDTO;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.service.MenuService;
import com.ghost.frame.modules.menu.vo.MenuApisVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单控制器。
 *
 * @author 34592
 */
@RestController
@RequestMapping("${api}/menu")
@Tag(name = "菜单管理", description = "菜单")
@RequiredArgsConstructor
public class MenuController extends BaseController {
  
  private final MenuService menuService;
  
  /**
   * 查询菜单列表。
   *
   * @param menuName 菜单名称
   * @return 菜单分页结果
   */
  @GetMapping("/list")
  @Operation(summary = "分页查询菜单")
  public Response<List<Menu>> listMenus(
      @Schema(description = "菜单名称") String menuName
  ){
    return Response.success(menuService.listMenu(menuName));
  }
  
  /**
   * 添加菜单。
   *
   * @param menu 菜单
   * @return 添加结果
   */
  @PostMapping("/save")
  @Operation(summary = "添加菜单")
  public Response<String> saveMenu(@RequestBody Menu menu){
    menuService.saveMenu(menu);
    return Response.success("添加菜单成功");
  }
  
  /**
   * 根据 ID 获取菜单。
   *
   * @param id ID
   * @return 菜单
   */
  @GetMapping("/getById/{id}")
  @Operation(summary = "根据 ID 获取菜单")
  public Response<Menu> getById(@PathVariable Long id){
    return Response.success(menuService.getById(id));
  }
  
  /**
   * 更新菜单。
   *
   * @param menu 菜单
   * @return 更新结果
   */
  @PutMapping("/update")
  @Operation(summary = "更新菜单")
  public Response<String> updateById(@RequestBody Menu menu){
    menuService.updateMenu(menu);
    return Response.success("更新菜单成功");
  }

  /**
   * 删除菜单。
   * 
   * @param id  菜单ID
   * @return 删除结果
   */
  @DeleteMapping("/delete/{id}")
  @Operation(summary = "删除菜单")
  public Response<String> deleteById(@PathVariable Long id){
    menuService.deleteById(id);
    return Response.success("删除菜单成功");
  }
  
  /**
   * 根据菜单 ID 获取功能列表。
   *
   * @param id 菜单 ID
   * @return 功能列表
   */
  @GetMapping("/getMenuApis/{id}")
  @Operation(summary = "根据菜单ID获取功能列表")
  public Response<MenuApisVO> getMenuApis(@PathVariable Long id) {
    return Response.success(menuService.getMenuApis(id));
  }
  
  /**
   * 绑定功能接口。
   *
   * @param dto 绑定功能接口参数
   * @return 绑定结果
   */
  @PostMapping("/bindApi")
  @Operation(summary = "绑定功能接口")
  public Response<String> bindApi(@RequestBody MenuBindingApiDTO dto) {
    menuService.bindApi(dto);
    return Response.success("绑定功能成功");
  }
  
  /**
   * 解绑功能接口。
   *
   * @param dto 解绑功能接口参数
   * @return 解绑结果
   */
  @DeleteMapping("/unbindApi")
  @Operation(summary = "解绑功能接口")
  public Response<String> unbindApi(@RequestBody MenuBindingApiDTO dto) {
    return Response.success(menuService.unbindApi(dto));
  }
}