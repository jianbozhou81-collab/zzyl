package com.zzyl.common.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * 身份证号码工具类
 * 
 * @author ruoyi
 */
public class IdCardUtils
{
    /**
     * 从身份证号码中提取出生日期
     * 
     * @param idCard 18位身份证号码
     * @return 出生日期的LocalDateTime对象，如果身份证号码无效则返回null
     */
    public static LocalDateTime getBirthDate(String idCard)
    {
        if (!isValidIdCard(idCard))
        {
            return null;
        }
        
        String birthDateStr = idCard.substring(6, 14);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate localDate = LocalDate.parse(birthDateStr, formatter);
        return localDate.atStartOfDay();
    }

    /**
     * 根据身份证号码计算年龄
     * 
     * @param idCard 18位身份证号码
     * @return 年龄，如果身份证号码无效则返回null
     */
    public static Integer getAge(String idCard)
    {
        if (!isValidIdCard(idCard))
        {
            return null;
        }
        
        LocalDateTime birthDate = getBirthDate(idCard);
        if (birthDate == null)
        {
            return null;
        }
        
        LocalDate birthLocalDate = birthDate.toLocalDate();
        LocalDate now = LocalDate.now();
        return Period.between(birthLocalDate, now).getYears();
    }

    /**
     * 根据身份证号码获取性别
     * 
     * @param idCard 18位身份证号码
     * @return 0:男，1:女，如果身份证号码无效则返回null
     */
    public static Integer getGender(String idCard)
    {
        if (!isValidIdCard(idCard))
        {
            return null;
        }
        
        char genderChar = idCard.charAt(16);
        int genderNum = Character.getNumericValue(genderChar);
        
        return genderNum % 2 == 0 ? 1 : 0;
    }

    /**
     * 验证身份证号码是否有效（基础验证）
     * 
     * @param idCard 身份证号码
     * @return true表示格式有效，false表示格式无效
     */
    private static boolean isValidIdCard(String idCard)
    {
        if (idCard == null || idCard.length() != 18)
        {
            return false;
        }
        
        // 检查前17位是否为数字
        for (int i = 0; i < 17; i++)
        {
            if (!Character.isDigit(idCard.charAt(i)))
            {
                return false;
            }
        }
        
        // 检查最后一位是否为数字或X
        char lastChar = idCard.charAt(17);
        if (!Character.isDigit(lastChar) && lastChar != 'X' && lastChar != 'x')
        {
            return false;
        }
        
        return true;
    }
}
