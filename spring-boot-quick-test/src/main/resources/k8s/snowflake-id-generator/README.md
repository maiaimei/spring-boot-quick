# Snowflake ID Generator K8s Deployment Guide

## Overview

This directory contains Kubernetes deployment configurations for the Snowflake ID Generator with datacenter and worker ID support.

```
┌─────────────────────────────────────────────────┐
│           README.md (入口文档)                    │
│     👈 从这里开始，了解整体架构和使用方法          │
└──────────────┬──────────────────────────────────┘
               │ 指引你阅读其他文件
               ▼
┌─────────────────────────────────────────────────┐
│         configmap.yaml (配置中心)                 │
│     👈 存储环境变量配置（datacenterId等）         │
└──────────────┬──────────────────────────────────┘
               │ 被引用
        ┌──────┴──────┐
        ▼             ▼
┌──────────────┐  ┌────────────────────────────────┐
│ deployment   │  │  statefulset.yaml (推荐)        │
│ .yaml        │  │  👈 实际部署的工作负载           │
│ (简单场景)   │  │  👈 引用configmap的配置          │
└──────────────┘  └────────┬───────────────────────┘
                           │ 可选的管理方式
                           ▼
                  ┌────────────────────────┐
                  │ kustomization.yaml     │
                  │ 👈 高级管理工具配置      │
                  │ 👈 组合以上所有资源      │
                  └────────────────────────┘

```

为什么推荐StatefulSet而不是Deployment？

StatefulSet提供稳定的网络标识和持久化存储，适合需要唯一标识的应用，如Snowflake ID Generator。每个Pod在StatefulSet中都有一个唯一的名称和稳定的网络标识，这使得分配worker
ID变得简单和可靠。而Deployment则更适合无状态应用，无法保证Pod的顺序和稳定性，不适合需要唯一标识的场景。

| 特性         | StatefulSet ✅                 | Deployment                     |
|------------|-------------------------------|--------------------------------|
| Pod命名      | 稳定: `app-0`, `app-1`, `app-2` | 随机: `app-abc123`, `app-def456` |
| WorkerId分配 | 自动: 通过Pod序号                   | 手动: 需要为每个Pod单独设置               |
| 启动顺序       | 有序: `0→1→2`                   | 无序: 同时启动                       |
| 适用场景       | 有状态服务（如ID生成器）                 | 无状态服务                          |

## Configuration Methods

### Method 1: Using Environment Variables (Recommended)

Set environment variables in your pod spec:

- `SNOWFLAKE_DATACENTER_ID`: Datacenter/Cluster ID (0-31)
- `SNOWFLAKE_WORKER_ID`: Worker/Pod ID (0-31)

### Method 2: Using System Properties

Pass JVM arguments:

- `-Dsnowflake.datacenter-id=1`
- `-Dsnowflake.worker-id=0`

## Deployment Scenarios

### Scenario 1: Multiple Clusters

Deploy to different clusters with unique datacenter IDs:

- Cluster A: DATACENTER_ID=1
- Cluster B: DATACENTER_ID=2
- Cluster C: DATACENTER_ID=3

### Scenario 2: Multiple Pods per Cluster

Use StatefulSet to assign unique worker IDs to each pod.

## Quick Start

1. Update ConfigMap with your datacenter ID
2. Deploy using StatefulSet for automatic worker ID assignment
3. Verify logs show correct configuration

## Testing

Check pod logs to verify ID generator configuration:
