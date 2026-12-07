package krap.com.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class MessagePageDto {

    @Min(value = 1, message = "pageNo必须大于0")
    private Integer pageNo = 1;

    @Min(value = 1, message = "pageSize必须大于0")
    @Max(value = 100, message = "pageSize不能超过100")
    private Integer pageSize = 20;

    private Long senderId;
    private Long receiverId;
}
