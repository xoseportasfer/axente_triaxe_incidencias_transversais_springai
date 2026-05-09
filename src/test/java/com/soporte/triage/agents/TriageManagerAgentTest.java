package com.soporte.triage.agents;

import com.soporte.triage.state.AgentMessage;
import com.soporte.triage.state.AgentState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TriageManagerAgentTest {

    @Test
    void shouldMoveThroughConfiguredPhasesAndFinish() {
        TriageManagerAgent manager = new TriageManagerAgent();
        AgentState state = new AgentState();
        List<String> phases = List.of("a", "b", "c");

        assertThat(manager.decideNext(state, phases)).isEqualTo("a");
        state.addMessage(new AgentMessage("a", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("b");
        state.addMessage(new AgentMessage("b", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("c");
        state.addMessage(new AgentMessage("c", "done"));
        assertThat(manager.decideNext(state, phases)).isEqualTo("FINISH");
    }

    @Test
    void shouldAllowRetryUpToConfiguredLimit() {
        TriageManagerAgent manager = new TriageManagerAgent();
        AgentState state = new AgentState();
        state.registerFailure("a", "error");
        assertThat(manager.shouldRetry(state, "a", 1)).isTrue();
        state.registerFailure("a", "error");
        assertThat(manager.shouldRetry(state, "a", 1)).isFalse();
    }
}
