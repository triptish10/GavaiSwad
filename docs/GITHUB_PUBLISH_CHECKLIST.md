# GitHub Publishing Checklist

## Before publishing

- Confirm that the project/client owner permits public sharing of the internship code and product images.
- Keep the repository private until the permission and secret checks below are complete.
- Confirm that `.env`, passwords, MySQL dumps, private customer details and Razorpay secrets are not tracked.
- Review recent Git history as well as the current working tree; removing a secret from the latest file does not remove it from old commits.

## Add the documentation pack

Copy the contents of this pack into the root of your existing local `GavaiSwad` repository, allowing `README.md` and `.gitignore` to be replaced and the `docs/` folder to be added. Do not replace your existing `src/` folder with an older ZIP just to update the README.

Then, from the repository root:

```bash
git status --short
git add README.md .gitignore .env.example docs/
git commit -m "docs: polish Gavai Swad project documentation"
git push origin main
```

If your branch is not named `main`, push the branch currently checked out.

## Optional cleanup of IDE files already tracked by Git

The revised `.gitignore` prevents new IDE metadata from being added, but it does not untrack files already committed. To remove Eclipse/STS metadata from Git while keeping local files on disk, run:

```bash
git rm -r --cached .settings .classpath .project
git add .gitignore
git commit -m "chore: stop tracking local IDE metadata"
git push origin main
```

Run the command only if those files exist in the repository and you do not need them shared with collaborators.

## After pushing

- Open the GitHub repository page and confirm the README renders screenshots and Mermaid architecture.
- Confirm the live demo links work.
- Pin GavaiSwad on your GitHub profile.
- Only change the repository visibility to Public after owner permission and secret-history checks.
