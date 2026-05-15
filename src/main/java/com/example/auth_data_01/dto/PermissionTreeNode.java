package com.example.auth_data_01.dto;

import com.example.auth_data_01.util.TreeUtil;
import lombok.Data;
import java.util.List;

@Data
public class PermissionTreeNode implements TreeUtil.TreeNode {
    private Long permissionId;
    private Long tenantId;
    private Long parentId;
    private String permissionName;
    private String permissionCode;
    private String type;
    private String component;
    private List<PermissionTreeNode> children;

    @Override
    public Long getId() {
        return permissionId;
    }

    @Override
    public Long getParentId() {
        return parentId != null ? parentId : 0L;
    }

    @Override
    public void setChildren(List<?> children) {
        this.children = (List<PermissionTreeNode>) children;
    }

    @Override
    public List<?> getChildren() {
        return children;
    }
}