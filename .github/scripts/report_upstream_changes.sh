#!/usr/bin/env bash
# Reports commits of the original project that this fork does not contain yet, as a GitHub issue.
# It never merges, pushes or publishes anything.
#
# Environment:
#   FORK_REF  commit of the fork to compare against (default: HEAD)
#   DRY_RUN   if set to 1, print the report instead of touching issues
#   GH_REPO   repository of the fork, used by the GitHub CLI
set -euo pipefail

readonly UPSTREAM_REPOSITORY="jbosstools/jbosstools-server"
readonly UPSTREAM_BRANCH="main"
readonly ISSUE_TITLE="The original project has new commits"
readonly MAX_LISTED_COMMITS=50

fork_ref="${FORK_REF:-HEAD}"

git fetch --quiet "https://github.com/${UPSTREAM_REPOSITORY}.git" "${UPSTREAM_BRANCH}"
upstream_head="$(git rev-parse FETCH_HEAD)"
# --cherry-pick leaves out commits whose patch the fork already contains, e.g. after a cherry-pick.
# Several commits squashed into one are still reported.
missing="$(git rev-list --count --cherry-pick --right-only "${fork_ref}...${upstream_head}")"

if [ "${missing}" -eq 0 ]; then
    echo "No new commits in ${UPSTREAM_REPOSITORY}."
    exit 0
fi

merge_base="$(git merge-base "${fork_ref}" "${upstream_head}")"
marker="<!-- upstream-head:${upstream_head} -->"

# The commit list is indented as a code block, so that "@name" or "#123" in commit subjects
# neither notify anyone nor create cross references.
body="$(
    printf '%s\n\n' "${marker}"
    printf 'Commits in %s missing in this fork: %s\n\n' "${UPSTREAM_REPOSITORY}" "${missing}"
    git log --max-count="${MAX_LISTED_COMMITS}" --cherry-pick --right-only --format='    %h %cs %s' "${fork_ref}...${upstream_head}"
    printf '\nChanges: https://github.com/%s/compare/%s...%s\n\n' \
        "${UPSTREAM_REPOSITORY}" "${merge_base}" "${upstream_head}"
    printf 'Merge on a separate branch, build and test. A push to main publishes the update site.\n'
)"

if [ "${DRY_RUN:-0}" = "1" ]; then
    printf 'DRY RUN - title: %s\n%s\n' "${ISSUE_TITLE}" "${body}"
    exit 0
fi

# A closed report for the same state means it has been dealt with, so do not open it again.
reported="$(gh issue list --state all --limit 1000 --json body \
    --jq "[.[] | select(.body | contains(\"${marker}\"))] | length")"
if [ "${reported}" -gt 0 ]; then
    echo "This state of ${UPSTREAM_REPOSITORY} has been reported before."
    exit 0
fi

open_issue="$(gh issue list --state open --limit 200 --json number,title \
    --jq "[.[] | select(.title == \"${ISSUE_TITLE}\")][0].number // empty")"
if [ -n "${open_issue}" ]; then
    gh issue edit "${open_issue}" --body "${body}"
    gh issue comment "${open_issue}" --body "There are further commits. The description has been updated."
else
    gh issue create --title "${ISSUE_TITLE}" --body "${body}"
fi
