# From a local project to GitHub

This guide uses Santorini as an example. The process works for a small script or a larger application: keep the related source files in a project folder, track that folder with Git, and publish its commits to a GitHub repository.

## The pieces

| Term | Meaning |
| --- | --- |
| Project folder | The files on your computer: source code, documentation, assets, and dependency files. |
| Git repository | The project plus its local history, stored in the hidden `.git` folder. |
| Commit | A saved snapshot of the changes you selected. A commit is local until you push it. |
| GitHub repository | The online copy that you can share with other people. |
| Remote | A named address for an online repository. `origin` usually names your personal GitHub destination. |
| Push | Upload your local commits to the remote repository. |

## What was done for Santorini

1. **Inspect the folder and history.** The game was already a Git repository connected to the course organization. Its commits contained the Java model, React frontend, tests, and design PDFs.
2. **Prepare a separate personal copy.** Preserve that development history while keeping the original course folder separate. Untracked exam-prep material is not part of the game repository.
3. **Prepare the files.** Add a project README, organize design PDFs in `docs/design/`, remove tracked Mac metadata from the current version, and expand `.gitignore` for generated files and local settings.
4. **Verify the project.** Run the Java tests, frontend lint check, and frontend build. Fix the two frontend lint issues found during preparation.
5. **Create an empty personal repository.** Use `tpcherian/Santorini` and the requested public visibility. Leave GitHub's initial README, license, and gitignore options unchecked because the local project already supplies its files and history.
6. **Connect the personal destination.** Keep the course address under the name `upstream` and use `origin` for the personal repository.
7. **Commit and push.** Save the preparation changes locally and upload the `main` branch. Check the online files and branch afterward.

## A brand-new personal project

Put the files in their own folder first. Even a one-file program benefits from a short README explaining what it does and how to run it.

Before uploading, include the source, required assets, and dependency manifests. Use `.gitignore` to exclude generated output, installed dependencies, local environment files, and personal notes. For example, Santorini excludes `target/`, `frontend/node_modules/`, and `frontend/dist/`.

### 1. Start Git in the project folder

```bash
cd /path/to/your-project
git init -b main
git status
```

Run `git init` only when the folder is not already a Git repository. If it already has a `.git` folder, inspect it with `git status` and `git remote -v` instead.

### 2. Select and save your files

After reviewing `.gitignore`, select the files to include. This example assumes a `src/` folder; use the filenames that actually exist in your project.

```bash
git add README.md .gitignore src/
git diff --cached --stat
git commit -m "Initial project"
```

`git add` selects changes for the next commit. `git diff --cached` lets you review that selection. `git commit` saves it in the local history.

### 3. Create the empty repository on GitHub

Go to **https://github.com/new**, select your personal account, choose a repository name, and select Public or Private. Leave the README, license, and gitignore initialization options unchecked.

Choose **Public** when you want people with the link to browse your code. Choose **Private** when access should be limited to people you invite.

### 4. Connect and upload

Replace the example name below with the repository you created:

```bash
git remote add origin https://github.com/tpcherian/YOUR-REPO.git
git remote -v
git push -u origin main
```

Sign in to the GitHub account that owns the destination if prompted. Being signed into GitHub in a browser and having the correct account configured for terminal Git are separate things.

`-u` remembers the branch's upload destination, so later updates can use `git push`.

## A project already connected to a course repository

Santorini already had commits and an existing destination, so it did not need another `git init` or a new first commit. In a personal working copy, keep the original address as `upstream` and add your account as `origin`:

```bash
git remote rename origin upstream
git remote add origin https://github.com/tpcherian/Santorini.git
git push -u origin main
```

Inspect `git remote -v` before changing anything. Do not repeat the rename if `upstream` already exists. A separate personal repository can preserve the original history without being marked as a GitHub fork.

## Your normal update loop

Edit files in your personal working copy, then:

```bash
git status
git diff
git add README.md src/
git diff --cached
git commit -m "Describe what changed"
git push
```

Use the actual files you changed in `git add`. Run the project's checks before uploading code changes. If you edited the repository from another computer or on GitHub, run `git pull` with a clean working tree before starting new edits.

## When an upload fails

- **Permission denied:** check that Git is authenticated as the account with access to the destination.
- **Remote origin already exists:** inspect `git remote -v`; update or rename the existing connection rather than running `git init` again.
- **Rejected because the remote has commits:** inspect and combine the histories. Creating the GitHub repository empty avoids this initial mismatch.
- **Files missing online:** confirm they were added, committed, and pushed. Saving a file in your editor alone does not upload it.

References: [GitHub's local-project upload guide](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github) and [Git basics](https://docs.github.com/en/get-started/using-git/about-git).
