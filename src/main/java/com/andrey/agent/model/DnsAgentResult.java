package com.andrey.agent.model;

import com.andrey.agent.enums.TaskStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DnsAgentResult extends AbstractAgentResult {

    private List<String> a;
    private List<String> aaaa;
    private List<String> mx;
    private List<String> ns;
    private List<String> txt;

    public DnsAgentResult(List<String> a, List<String> aaaa, List<String> mx, List<String> ns, List<String> txt,
                          String resolvedIp, String error, TaskStatus status) {
        this.a = a;
        this.aaaa = aaaa;
        this.mx = mx;
        this.ns = ns;
        this.txt = txt;
        super.resolvedIp = resolvedIp;
        super.error = error;
        super.status = status;
    }
}
