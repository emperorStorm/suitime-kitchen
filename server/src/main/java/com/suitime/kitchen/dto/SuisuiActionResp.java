package com.suitime.kitchen.dto;

public class SuisuiActionResp<T> {

    private boolean success;
    private String message;
    private T data;

    public static <T> SuisuiActionResp<T> success(T data) {
        SuisuiActionResp<T> response = new SuisuiActionResp<>();
        response.setSuccess(true);
        response.setData(data);
        return response;
    }

    public static <T> SuisuiActionResp<T> fail(String message) {
        SuisuiActionResp<T> response = new SuisuiActionResp<>();
        response.setSuccess(false);
        response.setMessage(message == null || message.isBlank() ? "操作失败" : message);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
