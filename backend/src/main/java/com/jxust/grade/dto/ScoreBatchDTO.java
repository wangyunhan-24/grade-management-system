package com.jxust.grade.dto;


import java.util.List;

/**
 * 批量录入成绩参数
 */
public class ScoreBatchDTO {

    private Long offeringId;

    private List<ScoreItemDTO> items;

    public Long getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(Long offeringId) {
        this.offeringId = offeringId;
    }

    public List<ScoreItemDTO> getItems() {
        return items;
    }

    public void setItems(List<ScoreItemDTO> items) {
        this.items = items;
    }
}
