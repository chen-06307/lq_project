# 服务器部署指南

## 前置条件

服务器已安装：
- Java 17
- Nginx
- MySQL（端口 10130，密码已在 application-prod.properties 中配置）
- Redis

---

## 一、创建目录

```bash
sudo mkdir -p /opt/cms2
sudo mkdir -p /var/www/admin
sudo mkdir -p /var/www/news
```

---

## 二、配置 Nginx

```bash
sudo cp deploy/nginx.conf /etc/nginx/conf.d/cms2.conf
sudo nginx -t
sudo systemctl reload nginx
```

---

## 三、配置 systemd 服务

```bash
sudo cp deploy/cms2.service /etc/systemd/system/cms2.service
sudo systemctl daemon-reload
sudo systemctl enable cms2
sudo systemctl start cms2
```

查看日志：`sudo journalctl -u cms2 -f`

---

## 四、GitHub Actions 配置

无需额外配置 Secrets，Runner 已在服务器上。
之后 push 到 main/master 分支即可自动部署。

---

## 五、文件说明

| 文件 | 说明 |
|------|------|
| `.github/workflows/deploy.yml`（cms2） | push 后编译 jar，SCP 到服务器，重启服务 |
| `.github/workflows/deploy.yml`（vue-cms2） | push 后构建 dist/，SCP 到 /var/www/admin/ |
| `.github/workflows/deploy.yml`（vue-dept7） | push 后构建 dist/，SCP 到 /var/www/news/ |
| `deploy/nginx.conf` | Nginx 反向代理配置 |
| `deploy/cms2.service` | systemd 服务单元文件 |
