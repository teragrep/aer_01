/*
 * Teragrep syslog bridge for Microsoft Azure EventHub
 * Copyright (C) 2023-2026 Suomen Kanuuna Oy
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://github.com/teragrep/teragrep/blob/main/LICENSE>.
 *
 *
 * Additional permission under GNU Affero General Public License version 3
 * section 7
 *
 * If you modify this Program, or any covered work, by linking or combining it
 * with other code, such other code is not for that reason alone subject to any
 * of the requirements of the GNU Affero GPL version 3 as long as this Program
 * is the same Program as licensed from Suomen Kanuuna Oy without any additional
 * modifications.

 * The licensors reserve the right to revoke any or all additional
 * permissions granted under this section, with immediate effect
 * upon written notice to the affected licensee.
 *
 * Upon such revocation, the affected licensee shall retain all
 * rights granted under the GNU Affero General Public License
 * version 3, without the benefit of the revoked additional permissions.

 * Supplemented terms under GNU Affero General Public License version 3
 * section 7
 *
 * Origin of the software must be attributed to Suomen Kanuuna Oy. Any modified
 * versions must be marked as "Modified version of" The Program.
 *
 * Names of the licensors and authors may not be used for publicity purposes.
 *
 * No rights are granted for use of trade names, trademarks, or service marks
 * which are in The Program if any.
 *
 * Licensee must indemnify licensors and authors for any liability that these
 * contractual assumptions impose on licensors and authors.
 *
 * To the extent this program is licensed as part of the Commercial versions of
 * Teragrep, the applicable Commercial License may apply to this file if you as
 * a licensee so wish it.
 */
package com.teragrep.aer_01;

import com.azure.core.amqp.exception.AmqpException;
import com.azure.messaging.eventhubs.models.EventBatchContext;
import com.teragrep.aer_01.records.ParsedEventListFromEventBatchFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

public final class EventBatchConsumer implements AutoCloseable, Consumer<EventBatchContext> {

    private final ParsedEventConsumer parsedEventConsumer;
    private final Logger LOGGER = LoggerFactory.getLogger(EventBatchConsumer.class);

    EventBatchConsumer(final ParsedEventConsumer parsedEventConsumer) {
        this.parsedEventConsumer = parsedEventConsumer;
    }

    @Override
    public void accept(final EventBatchContext eventBatchContext) {
        LOGGER.info("EventBatchConsumer accepted new batch.");
        parsedEventConsumer.accept(new ParsedEventListFromEventBatchFactory(eventBatchContext).parsedEvents());

        // Update checkpoint after each event batch
        LOGGER.info("Calling updateCheckpoint after processing event batch.");
        try {
            eventBatchContext.updateCheckpoint();
            LOGGER.info("UpdateCheckpoint call completed successfully.");
        }
        catch (final AmqpException e) {
            LOGGER.error("UpdateCheckpoint call failed!", e);
            throw e;
        }

    }

    @Override
    public void close() {
        parsedEventConsumer.close();
    }
}
