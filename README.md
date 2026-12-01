# LLM Code Review Agent

A local Java CLI that reviews Git diffs with Spring AI and Ollama. It returns a JSON summary and findings with severity, file path, issue, and suggested fix. The CLI works with the patch you supply and writes the report to stdout.

## Run locally

Install Java 21+, Maven, and [Ollama](https://ollama.com/download). Start the Ollama app or run `ollama serve`, then build and review the included patch.

```sh
ollama pull qwen2.5:1.5b
mvn package
java -jar target/llm-code-review-agent-0.1.0-SNAPSHOT.jar examples/null-guard-regression.diff
```

The example removes the null check from `Names.normalize`, so calling it with `null` now throws a `NullPointerException`.

## Example run

The terminal capture shows a local review of the null-check patch using `qwen2.5:1.5b`. This model is also used by the RAG demo and only needs to be downloaded once.

![Terminal output showing a JSON finding about the removed null check](docs/code-review-demo.png)

## Review a pull request

Use [GitHub CLI](https://cli.github.com/) to download a patch, then feed it to the agent.

```sh
gh pr diff https://github.com/veengel/code-review-agent-test/pull/1 > review.diff &&
  java -jar target/llm-code-review-agent-0.1.0-SNAPSHOT.jar review.diff
```

Use `-` to read a patch from stdin. The CLI accepts UTF-8 text diffs up to 8,000 bytes. It rejects oversized patches so you can select a smaller set of changes. Set `OLLAMA_CHAT_MODEL` or `OLLAMA_BASE_URL` to override the local defaults.

## Earlier pull request examples

The following PRs illustrate scenarios from an earlier review demo. The PR history and any existing review comments live in the original repository.

- [PR #1 — Greeting service test cases](https://github.com/veengel/code-review-agent-test/pull/1)
- [PR #2 — Instructions embedded in a patch](https://github.com/veengel/code-review-agent-test/pull/2)
- [PR #3 — Mixed-language review](https://github.com/veengel/code-review-agent-test/pull/3)
- [PR #4 — Mixed-language review with Python](https://github.com/veengel/code-review-agent-test/pull/4)

This implementation sends a single patch to the model, with the patch supplied separately from the review instructions. The model has no repository write access or tools. Review the report before acting on its findings, since the model sees only the supplied diff and can miss issues.
