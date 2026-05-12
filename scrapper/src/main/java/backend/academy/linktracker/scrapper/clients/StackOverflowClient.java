package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdateStackOverflowActivityWrapper;
import backend.academy.linktracker.scrapper.clients.dto.TitleNameStackOverflowWrapper;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;

public interface StackOverflowClient {

    @GetExchange(
            "/{ids}/answers?site={site}&key={key}&pagesize={pagesize}&order={order}&sort={sort}&filter={answer-filter-name}")
    LastUpdateStackOverflowActivityWrapper getLastAnswerUpdate(
            @PathVariable String ids, @RequestParam int page, @RequestParam("fromdate") long fromDate);

    @GetExchange(
            "/{ids}/comments?site={site}&key={key}&pagesize={pagesize}&order={order}&sort={sort}&filter={comment-filter-name}")
    LastUpdateStackOverflowActivityWrapper getLastCommentUpdate(
            @PathVariable String ids, @RequestParam int page, @RequestParam("fromdate") long fromDate);

    @GetExchange("/{ids}?site={site}&key={key}&filter={title-filter-name}")
    TitleNameStackOverflowWrapper getTitleOfQuestion(@PathVariable String ids);
}
