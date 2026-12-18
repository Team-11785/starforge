/**
 * Vision pose rejection as strategies. Each {@link RejectionRule} drops one kind of bad pose and
 * names a {@link RejectReason}; {@link RejectionPipeline} runs them in order and {@link
 * StandardRejectionRules} builds the usual list from {@link RejectionLimits}.
 */
package org.team11785.starforge.vision.reject;
