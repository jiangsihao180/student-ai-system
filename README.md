# 学生信息管理查询系统

基于 Spring Boot + Maven 的学生信息管理查询系统，集成 AI 问答与 RAG 检索增强能力，实现学生信息查询、课程数据检索和智能问答。

## 项目简介

本项目为课程实践项目，目标是在传统学生信息管理系统的基础上，接入本地大模型与 RAG 检索增强技术，使 AI 能够结合项目中的学生、课程等业务数据进行回答，而不是进行无关的通用聊天。

## 技术栈

- JDK 21
- Spring Boot 3.x
- Maven
- MySQL
- Spring AI
- Ollama
- Qwen 本地大模型
- RAG 检索增强生成

## 项目结构

```text
src/main/java/com/campus/study
├── entity        # 实体类
├── repository    # 数据访问层
├── service       # 业务逻辑层
├── controller    # 接口控制层
└── config        # 配置类

src/main/resources
├── application.yaml
└── 数据库初始化脚本及 RAG 数据文件
