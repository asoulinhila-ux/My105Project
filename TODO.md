# Chatbot Scripted Flow Plan

## Information Gathered
- chat.html: Basic RTL chatbot UI with input/send
- script.js: Free chat logic, form handler
- SentimentAnalyzer.java: Keyword matching, score 1-5
- ReportHandler.java: Parses only "description", returns priority/status
- Keywords match user spec

## Plan
1. Backend:
   - SentimentAnalyzer.java: Simplify to 1/5 binary (any keyword=5)
   - ReportHandler.java: Parse full profile (user_name, age, description, location, parties), generate case_id, POST full JSON, return {case_id, priority, status}

2. Frontend chat.html/script.js:
   - Single input field, state machine (0-7 steps)
   - Step-specific bot prompts
   - Profile object storage
   - Step 4: priority_check via fetch
   - Step 7: POST profile to /api/report, show case_id
   - RTL bubbles (bot left-aligned, user right)
   - Disable input during bot response

3. JSON Structure example:
```json
{
  "profile": {
    "user_name": "אנונימי",
    "user_age": 16,
    "incident_description": "text",
    "incident_location": "בית ספר",
    "involved_parties": "חברים",
    "priority": 5,
    "case_id": "CASE123"
  }
}
```

## Dependent Files
- chat.html, script.js, SentimentAnalyzer.java, ReportHandler.java

## Followup steps
- Recompile Java (`cd .. && javac *.java && java Server`)
- Test chat flow end2end
- Browser refresh

Confirm plan? Reply yes to proceed.

