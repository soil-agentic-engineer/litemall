package org.linlinjava.litemall.admin.web;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.shiro.authz.annotation.*;
import org.linlinjava.litemall.admin.annotation.RequiresPermissionsDesc;
import org.linlinjava.litemall.core.util.ResponseUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 权限测试接口，用于验证 shiro 注解的访问控制效果
 */
@RestController
@RequestMapping("/admin/index")
public class AdminIndexController {
    private final Log logger = LogFactory.getLog(AdminIndexController.class);

    /**
     * 无访问限制的健康检查接口
     *
     * @return 服务问候语
     */
    @RequestMapping("/index")
    public Object index() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 仅允许游客（未登录用户）访问
     *
     * @return 服务问候语
     */
    @RequiresGuest
    @RequestMapping("/guest")
    public Object guest() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要登录后才能访问
     *
     * @return 服务问候语
     */
    @RequiresAuthentication
    @RequestMapping("/authn")
    public Object authn() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要已登录用户或记住我用户才能访问
     *
     * @return 服务问候语
     */
    @RequiresUser
    @RequestMapping("/user")
    public Object user() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要拥有 admin 角色才能访问
     *
     * @return 服务问候语
     */
    @RequiresRoles("admin")
    @RequestMapping("/admin")
    public Object admin() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要拥有 admin2 角色才能访问
     *
     * @return 服务问候语
     */
    @RequiresRoles("admin2")
    @RequestMapping("/admin2")
    public Object admin2() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要 index:permission:read 权限才能访问
     *
     * @return 服务问候语
     */
    @RequiresPermissions("index:permission:read")
    @RequiresPermissionsDesc(menu = {"其他", "权限测试"}, button = "权限读")
    @GetMapping("/read")
    public Object read() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

    /**
     * 需要 index:permission:write 权限才能访问
     *
     * @return 服务问候语
     */
    @RequiresPermissions("index:permission:write")
    @RequiresPermissionsDesc(menu = {"其他", "权限测试"}, button = "权限写")
    @PostMapping("/write")
    public Object write() {
        return ResponseUtil.ok("hello world, this is admin service");
    }

}
