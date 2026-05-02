/**
 * Data carriers passed between the REST layer, workflow code, and activity code.
 *
 * <p>These types are serialized into Temporal event history payloads. Keep them:
 *
 * <ul>
 *   <li><strong>Immutable-friendly</strong> — prefer clear constructors or Java records where possible.
 *   <li><strong>Stable</strong> — changing field names or types can break compatibility for in-flight histories
 *       (Temporal versioning addresses long-running workflow evolution; this demo keeps shapes simple).
 *   <li><strong>Pure data</strong> — no Temporal SDK calls here; workflows and activities own orchestration/side effects.
 * </ul>
 *
 * <p><strong>Vocabulary:</strong> a <em>Workflow Definition</em> is the interface + implementation type; a
 * <em>Workflow Execution</em> is a running instance keyed by {@code Workflow Id} and a server-assigned {@code Run Id}.
 */
package com.example.temporaldemo.model;
