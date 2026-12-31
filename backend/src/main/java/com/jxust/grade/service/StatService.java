package com.jxust.grade.service;

import com.jxust.grade.mapper.OfferingMapper;
import com.jxust.grade.mapper.StatMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 成绩统计分析服务
 */
@Service
public class StatService {

    public StatService(StatMapper statMapper, OfferingMapper offeringMapper) {
        this.statMapper = statMapper;
        this.offeringMapper = offeringMapper;
    }

    private final StatMapper statMapper;
    private final OfferingMapper offeringMapper;

    public Map<String, Object> overview() {
        return statMapper.overview();
    }

    public Map<String, Object> offeringStat(Long offeringId) {
        Map<String, Object> summary = statMapper.offeringSummary(offeringId);
        Map<String, Object> distribution = statMapper.distribution(offeringId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("offering", offeringMapper.findById(offeringId));
        result.put("summary", summary == null ? Map.of() : summary);
        result.put("distribution", distribution == null ? Map.of() : distribution);
        return result;
    }

    public List<Map<String, Object>> classRank(String semester) {
        return statMapper.classRank(semester);
    }

    public List<Map<String, Object>> majorRank(String semester) {
        return statMapper.majorRank(semester);
    }

    public Map<String, Object> studentStat(Long studentId) {
        Map<String, Object> summary = statMapper.studentSummary(studentId);
        Integer rank = statMapper.studentRank(studentId);
        Integer classSize = statMapper.classStudentCount(studentId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("summary", summary == null ? Map.of() : summary);
        result.put("rank", rank == null ? 0 : rank);
        result.put("classSize", classSize == null ? 0 : classSize);
        return result;
    }
}
