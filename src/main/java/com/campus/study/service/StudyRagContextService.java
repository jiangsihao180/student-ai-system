package com.campus.study.service;

/**
 * AI/RAG 业务数据检索上下文服务。
 * <p>
 * 负责从学生、教师、班级、课程及选课成绩业务库中检索与用户问题相关的真实记录，
 * 并格式化为结构化文本上下文，供后续 Spring AI + Ollama (Qwen) RAG 问答使用。
 */
public interface StudyRagContextService {

    /**
     * 根据用户自然语言问题中的关键字，检索匹配的学生、课程、选课成绩与教师班级信息，
     * 返回可直接拼接到大模型 Prompt 中的业务数据上下文。
     *
     * @param query 用户提问或检索关键字
     * @param limit 每类业务数据最多返回的条数（传 {@code <= 0} 时使用默认值 10）
     * @return 格式化的业务数据上下文文本
     */
    String buildContextForQuery(String query, int limit);

    /**
     * 构建指定学生的完整学业档案与选课成绩上下文（适合“某学生成绩/选课/学分分析”类问答）。
     *
     * @param studentNo 学号
     * @return 格式化的学生学业上下文文本
     */
    String buildStudentContext(String studentNo);

    /**
     * 构建指定课程的授课信息与成绩统计上下文（适合“某课程平均分/及格率/授课情况”类问答）。
     *
     * @param courseNo 课程编号
     * @param semester 学期（可为 null，表示统计全部学期）
     * @return 格式化的课程上下文文本
     */
    String buildCourseContext(String courseNo, String semester);
}
