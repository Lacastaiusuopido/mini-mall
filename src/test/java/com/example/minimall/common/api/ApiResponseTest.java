package com.example.minimall.common.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


class ApiResponseTest {

    @Test
    void successWrapsDataWithSuccessCode() {
        ApiResponse<String> response = ApiResponse.success("ok");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getCode()).isEqualTo("0");
        assertThat(response.getMessage()).isEqualTo("success");
        assertThat(response.getData()).isEqualTo("ok");
    }

    @Test
    void failWrapsErrorCodeAndMessage() {
        ApiResponse<Void> response = ApiResponse.fail(ErrorCode.BAD_REQUEST, "参数错误");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getCode()).isEqualTo(ErrorCode.BAD_REQUEST.getCode());
        assertThat(response.getMessage()).isEqualTo("参数错误");
        assertThat(response.getData()).isNull();
    }
}
