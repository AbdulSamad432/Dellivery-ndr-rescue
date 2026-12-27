
-- V7: Persist structured conversation state

ALTER TABLE conversations
ADD COLUMN context_data JSONB NOT NULL DEFAULT '{}'::jsonb;

COMMENT ON COLUMN conversations.context_data IS
'Structured workflow state for the conversation agent. Stores collected information, pending questions, and proposed actions.';
