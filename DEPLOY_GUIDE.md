# 🚀 项目部署完整指南

## 一、前置条件确认

- [ ] 云服务器（Linux系统，推荐CentOS 7+或Ubuntu 18+）
- [ ] 服务器IP和root密码
- [ ] GitHub账号和代码仓库
- [ ] XShell/FinalShell等SSH工具

---

## 二、首次部署（约30分钟）

### 2.1 连接服务器

```bash
ssh root@你的服务器IP
```

### 2.2 安装Java环境

```bash
# 安装Java 17
yum install -y java-17-openjdk java-17-openjdk-devel

# 验证安装
java -version

# 设置JAVA_HOME（可选）
echo 'export JAVA_HOME=/usr/lib/jvm/java-17-openjdk' >> /etc/profile
source /etc/profile
```

### 2.3 安装MySQL

```bash
# 下载MySQL yum仓库
wget https://dev.mysql.com/get/mysql80-community-release-el7-3.noarch.rpm
rpm -ivh mysql80-community-release-el7-3.noarch.rpm

# 安装MySQL
yum install -y mysql-community-server

# 启动MySQL
systemctl start mysqld
systemctl enable mysqld

# 获取临时密码
grep 'temporary password' /var/log/mysqld.log

# 登录并修改密码
mysql -u root -p
ALTER USER 'root'@'localhost' IDENTIFIED BY 'YourNewPassword123!';

# 创建数据库
CREATE DATABASE cms2 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2.4 安装Redis

```bash
# 安装Redis
yum install -y redis

# 启动Redis
systemctl start redis
systemctl enable redis

# 验证
redis-cli ping
# 应返回 PONG
```

### 2.5 安装Nginx

```bash
# 安装Nginx
yum install -y nginx

# 启动Nginx
systemctl start nginx
systemctl enable nginx

# 验证（浏览器访问服务器IP，应看到Nginx欢迎页）
```

### 2.6 创建部署目录

```bash
mkdir -p /opt/cms2
mkdir -p /var/www/admin
mkdir -p /var/www/news
```

### 2.7 上传并部署后端

在本地电脑操作（需要IDEA或Maven）：

```bash
# 在项目目录 cms2/ 下打包
mvn clean package -DskipTests

# 上传JAR到服务器（在本地执行）
scp target/cms2-0.0.1-SNAPSHOT.jar root@你的服务器IP:/opt/cms2/app.jar
```

在服务器上：

```bash
# 测试运行
cd /opt/cms2
java -jar app.jar

# 确认能正常启动后，Ctrl+C停止，配置systemd服务
```

### 2.8 配置后端服务

在服务器上创建服务文件：

```bash
cat > /etc/systemd/system/cms2.service << 'EOF'
[Unit]
Description=CMS2 Spring Boot Application
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/cms2
ExecStart=/usr/bin/java -jar /opt/cms2/app.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 重载配置并启动
systemctl daemon-reload
systemctl enable cms2
systemctl start cms2

# 查看状态
systemctl status cms2
```

### 2.9 构建并上传前端

在本地电脑操作：

```bash
# 构建管理后台
cd vue-cms2
npm install
npm run build
# 上传 dist/ 目录到服务器
scp -r dist/* root@服务器IP:/var/www/admin/

# 构建新闻门户
cd ../vue-dept7
npm install
npm run build
# 上传 dist/ 目录到服务器
scp -r dist/* root@服务器IP:/var/www/news/
```

### 2.10 配置Nginx

在服务器上：

```bash
cat > /etc/nginx/conf.d/cms2.conf << 'EOF'
server {
    listen 80;
    server_name _;

    # 后端API
    location /api/ {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 管理后台
    location /admin/ {
        alias /var/www/admin/;
        index index.html;
        try_files $uri $uri/ /admin/index.html;
    }

    # 新闻门户
    location /news/ {
        alias /var/www/news/;
        index index.html;
        try_files $uri $uri/ /news/index.html;
    }

    # 默认访问新闻门户
    location / {
        return 302 /news/;
    }
}
EOF

# 测试配置
nginx -t

# 重载Nginx
systemctl reload nginx
```

### 2.11 验证部署

在浏览器访问：
- 新闻门户：`http://服务器IP/news/`
- 管理后台：`http://服务器IP/admin/`
- 后端API：`http://服务器IP/api/`

---

## 三、配置自动部署（后续更新用）

### 3.1 在GitHub仓库创建Actions密钥

1. 打开GitHub仓库 → Settings → Secrets and variables → Actions
2. 创建以下Secrets：

| Name | Value | 说明 |
|------|-------|------|
| `SERVER_HOST` | 你的服务器IP | 服务器地址 |
| `SERVER_USERNAME` | root | SSH用户名 |
| `SERVER_PASSWORD` | 你的密码 | SSH密码 |

### 3.2 创建GitHub Actions配置

#### 后端自动部署（cms2）

创建文件 `.github/workflows/deploy-backend.yml`：

```yaml
name: Deploy Backend

on:
  push:
    branches: [ main, master ]
    paths:
      - 'cms2/**'

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3

    - name: Setup Java
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        maven-version: '3.8.6'

    - name: Build with Maven
      run: |
        cd cms2
        mvn clean package -DskipTests

    - name: Deploy to server
      uses: appleboy/scp-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        source: "cms2/target/*.jar"
        target: "/opt/cms2"
        strip_components: 2

    - name: Restart service
      uses: appleboy/ssh-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        script: |
          cd /opt/cms2
          mv app.jar app.jar.bak
          mv *.jar app.jar
          systemctl restart cms2
```

#### 管理后台自动部署（vue-cms2）

创建文件 `.github/workflows/deploy-admin.yml`：

```yaml
name: Deploy Admin Frontend

on:
  push:
    branches: [ main, master ]
    paths:
      - 'vue-cms2/**'

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3

    - name: Setup Node.js
      uses: actions/setup-node@v3
      with:
        node-version: '18'

    - name: Install dependencies
      run: |
        cd vue-cms2
        npm install

    - name: Build
      run: |
        cd vue-cms2
        npm run build

    - name: Deploy to server
      uses: appleboy/scp-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        source: "vue-cms2/dist/*"
        target: "/var/www/admin"
        strip_components: 2

    - name: Reload Nginx
      uses: appleboy/ssh-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        script: |
          systemctl reload nginx
```

#### 新闻门户自动部署（vue-dept7）

创建文件 `.github/workflows/deploy-news.yml`：

```yaml
name: Deploy News Frontend

on:
  push:
    branches: [ main, master ]
    paths:
      - 'vue-dept7/**'

jobs:
  deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3

    - name: Setup Node.js
      uses: actions/setup-node@v3
      with:
        node-version: '18'

    - name: Install dependencies
      run: |
        cd vue-dept7
        npm install

    - name: Build
      run: |
        cd vue-dept7
        npm run build

    - name: Deploy to server
      uses: appleboy/scp-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        source: "vue-dept7/dist/*"
        target: "/var/www/news"
        strip_components: 2

    - name: Reload Nginx
      uses: appleboy/ssh-action@master
      with:
        host: ${{ secrets.SERVER_HOST }}
        username: ${{ secrets.SERVER_USERNAME }}
        password: ${{ secrets.SERVER_PASSWORD }}
        script: |
          systemctl reload nginx
```

---

## 四、日常更新流程

### 首次部署后，后续更新流程：

```bash
# 1. 修改代码
# 2. 提交到GitHub
git add .
git commit -m "更新xxx功能"
git push

# 3. GitHub Actions自动触发部署
# 4. 等待1-2分钟，刷新页面查看更新
```

---

## 五、常见问题

### Q1: 后端启动失败怎么办？

```bash
# 查看日志
journalctl -u cms2 -f

# 检查MySQL和Redis是否运行
systemctl status mysqld
systemctl status redis
```

### Q2: 前端页面刷新404？

Nginx配置中的 `try_files` 已处理Vue Router的History模式。

### Q3: 如何查看部署状态？

```bash
# 查看GitHub Actions运行状态
# 打开GitHub仓库 → Actions 标签页

# 查看服务器服务状态
systemctl status cms2
```

### Q4: 如何回滚版本？

```bash
# 在服务器上
cd /opt/cms2
mv app.jar app.jar.new
mv app.jar.bak app.jar
systemctl restart cms2
```

---

## 六、答辩演示检查清单

- [ ] 新闻门户能正常访问（http://IP/news/）
- [ ] 管理后台能正常访问（http://IP/admin/）
- [ ] 能正常登录管理后台
- [ ] 新闻CRUD功能正常
- [ ] 用户/角色/权限管理正常
- [ ] 推送代码后能自动部署
- [ ] 服务器24小时运行，无需本地电脑

---

**部署完成！你的项目现在可以24小时运行了！** 🎉
