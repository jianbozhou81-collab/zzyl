package com.zzyl.nursing.dto;

import lombok.Data;

@Data
public class NursingDetailDto {

    private String elderName;//老人姓名
    private String idCard;// 身份证号码
    private String physicalExamInstitution;// 体检机构
    private String physicalReportUrl; //体检报告访问路径
}
