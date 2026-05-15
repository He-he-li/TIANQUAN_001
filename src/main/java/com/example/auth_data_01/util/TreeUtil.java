package com.example.auth_data_01.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TreeUtil {

    public static <T extends TreeNode> List<T> buildTree(List<T> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, T> nodeMap = nodes.stream()
                .collect(Collectors.toMap(TreeNode::getId, node -> node));

        List<T> roots = new ArrayList<>();

        for (T node : nodes) {
            Long parentId = node.getParentId();
            if (parentId == null || parentId == 0) {
                roots.add(node);
            } else {
                T parent = nodeMap.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    ((List<T>) parent.getChildren()).add(node);
                } else {
                    roots.add(node);
                }
            }
        }

        return roots;
    }

    public interface TreeNode {
        Long getId();
        Long getParentId();
        void setChildren(List<?> children);
        List<?> getChildren();
    }
}