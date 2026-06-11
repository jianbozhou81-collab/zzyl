package com.zzyl.nursing.vo;

import lombok.Data;

import java.util.List;

@Data
public class TreeVo {
    /**
     * id
     */
    private String value;
    /**
     * name
     */
    private String label;
    /**
     * tree子集
     */
    private List<TreeVo> children;
}
