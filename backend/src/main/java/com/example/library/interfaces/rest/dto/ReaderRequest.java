package com.example.library.interfaces.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReaderRequest {

    @NotBlank(message = "借书证号不能为空")
    @Size(max = 30, message = "借书证号不能超过 30 个字符")
    private String cardNo;

    @NotBlank(message = "读者姓名不能为空")
    @Size(max = 50, message = "读者姓名不能超过 50 个字符")
    private String name;

    @Size(max = 20, message = "手机号不能超过 20 个字符")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过 100 个字符")
    private String email;

    private Boolean status;
}
