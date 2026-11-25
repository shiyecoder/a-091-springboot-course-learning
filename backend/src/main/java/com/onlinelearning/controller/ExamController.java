package com.onlinelearning.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.onlinelearning.common.PageResult;
import com.onlinelearning.common.Result;
import com.onlinelearning.entity.Exam;
import com.onlinelearning.entity.ExamQuestion;
import com.onlinelearning.entity.ExamRecord;
import com.onlinelearning.mapper.ExamMapper;
import com.onlinelearning.mapper.ExamQuestionMapper;
import com.onlinelearning.mapper.ExamRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 考试管理控制器
 */
@RestController
@RequestMapping("/api/exam")
public class ExamController {

    @Autowired
    private ExamMapper examMapper;

    @Autowired
    private ExamQuestionMapper examQuestionMapper;

    @Autowired
    private ExamRecordMapper examRecordMapper;

    // ============ 考试管理 ============

    /** 分页查询考试列表 */
    @GetMapping("/list")
    public Result<PageResult<Exam>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Exam> list = examMapper.findList(courseId, title, status);
        PageInfo<Exam> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 根据ID查询考试 */
    @GetMapping("/{id}")
    public Result<Exam> getById(@PathVariable Long id) {
        return Result.success(examMapper.findById(id));
    }

    /** 查询课程下的考试(学生端) */
    @GetMapping("/course/{courseId}")
    public Result<List<Exam>> findByCourseId(@PathVariable Long courseId) {
        return Result.success(examMapper.findByCourseId(courseId));
    }

    /** 新增考试 */
    @PostMapping
    public Result<?> add(@RequestBody Exam exam) {
        examMapper.insert(exam);
        return Result.success("新增成功");
    }

    /** 更新考试 */
    @PutMapping
    public Result<?> update(@RequestBody Exam exam) {
        examMapper.update(exam);
        return Result.success("更新成功");
    }

    /** 删除考试 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        examMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ============ 考试题目管理 ============

    /** 分页查询考试题目 */
    @GetMapping("/question/list")
    public Result<PageResult<ExamQuestion>> questionList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long examId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExamQuestion> list = examQuestionMapper.findByExamId(examId);
        PageInfo<ExamQuestion> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 获取考试的所有题目(考试时使用) */
    @GetMapping("/question/exam/{examId}")
    public Result<List<ExamQuestion>> findQuestionsByExamId(@PathVariable Long examId) {
        return Result.success(examQuestionMapper.findByExamId(examId));
    }

    /** 新增考试题目 */
    @PostMapping("/question")
    public Result<?> addQuestion(@RequestBody ExamQuestion question) {
        examQuestionMapper.insert(question);
        return Result.success("新增成功");
    }

    /** 更新考试题目 */
    @PutMapping("/question")
    public Result<?> updateQuestion(@RequestBody ExamQuestion question) {
        examQuestionMapper.update(question);
        return Result.success("更新成功");
    }

    /** 删除考试题目 */
    @DeleteMapping("/question/{id}")
    public Result<?> deleteQuestion(@PathVariable Long id) {
        examQuestionMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // ============ 考试记录管理 ============

    /** 分页查询考试记录 */
    @GetMapping("/record/list")
    public Result<PageResult<ExamRecord>> recordList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long examId,
            @RequestParam(required = false) Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<ExamRecord> list = examRecordMapper.findList(examId, userId);
        PageInfo<ExamRecord> pageInfo = new PageInfo<>(list);
        return Result.success(new PageResult<>(pageInfo.getTotal(), list, pageNum, pageSize));
    }

    /** 提交考试(交卷) - 客观题自动批改，主观题待教师批改 */
    @PostMapping("/submit")
    public Result<?> submit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long examId = Long.valueOf(body.get("examId").toString());
        ExamRecord record = new ExamRecord();
        record.setExamId(examId);
        record.setUserId(userId);

        int objectiveScore = 0;
        boolean hasSubjective = false;
        List<?> answerList = (List<?>) body.get("answers");
        List<ExamQuestion> questions = examQuestionMapper.findByExamId(examId);

        if (answerList != null && questions != null) {
            com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(
                    com.alibaba.fastjson.JSON.toJSONString(answerList));
            for (ExamQuestion q : questions) {
                // 简答题(type=5)不自动批改
                if (q.getType() != null && q.getType() == 5) {
                    hasSubjective = true;
                    continue;
                }
                for (int i = 0; i < arr.size(); i++) {
                    com.alibaba.fastjson.JSONObject item = arr.getJSONObject(i);
                    if (q.getId().equals(item.getLong("questionId"))) {
                        String selected = item.getString("selectedAnswer");
                        if (q.getAnswer() != null && q.getAnswer().equals(selected)) {
                            objectiveScore += q.getScore();
                        }
                        break;
                    }
                }
            }
        }

        record.setObjectiveScore(objectiveScore);
        record.setScore(objectiveScore);
        record.setAnswers(com.alibaba.fastjson.JSON.toJSONString(answerList));

        if (hasSubjective) {
            record.setStatus(2); // 待批改(含主观题)
        } else {
            record.setStatus(1); // 已完成(全自动批改)
        }

        examRecordMapper.insert(record);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("score", objectiveScore);
        result.put("hasSubjective", hasSubjective);
        if (hasSubjective) {
            result.put("message", "客观题已自动批改，主观题等待教师批改");
        }
        return Result.success(result);
    }

    /** 教师批改主观题 */
    @PostMapping("/record/review")
    public Result<?> reviewRecord(@RequestBody Map<String, Object> body) {
        Long recordId = Long.valueOf(body.get("recordId").toString());
        Integer subjectiveScore = Integer.valueOf(body.get("subjectiveScore").toString());
        String comment = body.containsKey("comment") ? body.get("comment").toString() : "";

        ExamRecord record = examRecordMapper.findById(recordId);
        if (record == null) {
            return Result.error("记录不存在");
        }
        record.setSubjectiveScore(subjectiveScore);
        record.setScore((record.getObjectiveScore() != null ? record.getObjectiveScore() : 0) + subjectiveScore);
        record.setComment(comment);
        record.setStatus(1); // 已完成
        examRecordMapper.update(record);
        return Result.success("批改成功");
    }

    /** 根据ID查询考试记录详情 */
    @GetMapping("/record/{id}")
    public Result<ExamRecord> getRecordById(@PathVariable Long id) {
        return Result.success(examRecordMapper.findById(id));
    }
}
