package com.example.auth_data_01.dto;

import com.example.auth_data_01.util.TreeUtil;
import lombok.Data;
import java.util.List;

@Data
public class OrgTreeNode implements TreeUtil.TreeNode {
    private Long orgId;
    private Long tenantId;
    private Long parentId;
    private String ancestors;
    private String orgName;
    private List<OrgTreeNode> children;

    @Override
    public Long getId() {
        return orgId;
    }

    @Override
    public Long getParentId() {
        return parentId;
    }

    @Override
    public void setChildren(List<?> children) {
        this.children = (List<OrgTreeNode>) children;
    }

    @Override
    public List<?> getChildren() {
        return children;
    }
}