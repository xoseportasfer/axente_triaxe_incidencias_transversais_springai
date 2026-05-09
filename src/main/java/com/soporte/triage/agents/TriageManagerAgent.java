package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TriageManagerAgent {

    public String decideNext(AgentState state, List<String> phases) {
        if (phases == null || phases.isEmpty()) {
            return "FINISH";
        }
        if (state.getMessages().isEmpty()) {
            return phases.get(0);
        }

        AgentMessage lastMessage = state.getMessages().get(state.getMessages().size() - 1);
        String lastActor = lastMessage.name();
        int index = phases.indexOf(lastActor);

        if (index < 0) {
            return phases.get(0);
        }
        if (index == phases.size() - 1) {
            return "FINISH";
        }
        return phases.get(index + 1);
    }

    public boolean shouldRetry(AgentState state, String agentName, int maxRetriesPerAgent) {
        return state.getRetryCount(agentName) <= maxRetriesPerAgent;
    }
}
