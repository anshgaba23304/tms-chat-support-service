# Create GitHub repo from scratch

Run these in order in your terminal (from the project folder).

---

## 1. Go to the project folder

```bash
cd /Users/anshgaba/Desktop/project/tms-chat-support
```

---

## 2. Initialize Git and make the first commit (local only)

```bash
git init
git add .
git status
git commit -m "Initial commit: TMS chat support with onboarding flow and session-based chat"
```

---

## 3. Create the repo on GitHub

**Option A – Using the website (easiest)**

1. Open **https://github.com/new**
2. **Repository name:** e.g. `tms-chat-support`
3. **Description:** optional, e.g. "TMS Chat Support with onboarding flow"
4. Choose **Public** (or Private)
5. Do **not** check "Add a README" or ".gitignore" (you already have them)
6. Click **Create repository**

**Option B – Using GitHub CLI (if you use `gh`)**

```bash
gh auth login
gh repo create tms-chat-support --public --source=. --remote=origin --push
```

If you use Option B, you can skip steps 4 and 5 below (remote is added and push is done).

---

## 4. Connect this folder to your new GitHub repo

Replace `YOUR_USERNAME` with your GitHub username and `tms-chat-support` with the repo name if you used a different one:

```bash
git remote add origin https://github.com/YOUR_USERNAME/tms-chat-support.git
```

---

## 5. Push your code to GitHub

```bash
git branch -M main
git push -u origin main
```

---

## 6. (Optional) Use SSH instead of HTTPS

If you use SSH keys with GitHub:

```bash
git remote set-url origin git@github.com:YOUR_USERNAME/tms-chat-support.git
git push -u origin main
```

---

Done. Your project will be at: `https://github.com/YOUR_USERNAME/tms-chat-support`
