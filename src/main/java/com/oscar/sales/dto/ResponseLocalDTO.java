package com.oscar.sales.dto;

import java.time.ZonedDateTime;

public class ResponseLocalDTO {

    private String model;
    private ZonedDateTime createdAt;
    private String response;
    private boolean done;
    private String boolean_reason;
    private Integer[] context;
    private Long total_duration;
    private Long load_duration;
    private Long prompt_eval_count;
    private Long prompt_eval_duration;
    private Long eval_count;
    private Long eval_duration;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(ZonedDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public String getBoolean_reason() {
        return boolean_reason;
    }

    public void setBoolean_reason(String boolean_reason) {
        this.boolean_reason = boolean_reason;
    }

    public Integer[] getContext() {
        return context;
    }

    public void setContext(Integer[] context) {
        this.context = context;
    }

    public Long getTotal_duration() {
        return total_duration;
    }

    public void setTotal_duration(Long total_duration) {
        this.total_duration = total_duration;
    }

    public Long getLoad_duration() {
        return load_duration;
    }

    public void setLoad_duration(Long load_duration) {
        this.load_duration = load_duration;
    }

    public Long getPrompt_eval_count() {
        return prompt_eval_count;
    }

    public void setPrompt_eval_count(Long prompt_eval_count) {
        this.prompt_eval_count = prompt_eval_count;
    }

    public Long getPrompt_eval_duration() {
        return prompt_eval_duration;
    }

    public void setPrompt_eval_duration(Long prompt_eval_duration) {
        this.prompt_eval_duration = prompt_eval_duration;
    }

    public Long getEval_count() {
        return eval_count;
    }

    public void setEval_count(Long eval_count) {
        this.eval_count = eval_count;
    }

    public Long getEval_duration() {
        return eval_duration;
    }

    public void setEval_duration(Long eval_duration) {
        this.eval_duration = eval_duration;
    }
}
