/*
 * Copyright (c) 2019 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by arman on 2/7/2019.
 */

package com.adyen.checkout.dropin.internal.ui

import android.annotation.SuppressLint
import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.INVALID_TYPE
import com.adyen.checkout.components.core.internal.util.CurrencyUtils
import com.adyen.checkout.core.AdyenLogLevel
import com.adyen.checkout.core.Environment
import com.adyen.checkout.core.exception.CheckoutException
import com.adyen.checkout.core.internal.util.adyenLog
import com.adyen.checkout.dropin.R
import com.adyen.checkout.dropin.databinding.PaymentMethodsListHeaderBinding
import com.adyen.checkout.dropin.databinding.PaymentMethodsListItemBinding
import com.adyen.checkout.dropin.databinding.PaymentMethodsListNoteBinding
import com.adyen.checkout.dropin.databinding.RemovablePaymentMethodsListItemBinding
import com.adyen.checkout.dropin.internal.ui.model.GiftCardPaymentMethodModel
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodDisclaimerModel
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodHeader
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodListItem
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodModel
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodNote
import com.adyen.checkout.dropin.internal.ui.model.StoredPaymentMethodModel
import com.adyen.checkout.dropin.internal.ui.model.mapToStoredPaymentMethodItem
import com.adyen.checkout.ui.core.internal.ui.loadLogo
import com.adyen.checkout.ui.core.internal.ui.view.AdyenSwipeToRevealLayout
import com.adyen.checkout.ui.core.internal.ui.view.LogoTextAdapter
import com.adyen.checkout.ui.core.internal.util.CustomTabsLauncher

internal class PaymentMethodAdapter @JvmOverloads constructor(
    private val onPaymentMethodSelectedCallback: OnPaymentMethodSelectedCallback? = null,
    private val onStoredPaymentRemovedCallback: OnStoredPaymentRemovedCallback? = null,
    private val onUnderlayExpandListener: ((AdyenSwipeToRevealLayout) -> Unit)? = null
) : ListAdapter<PaymentMethodListItem, RecyclerView.ViewHolder>(PaymentMethodDiffCallback) {

    override fun getItemViewType(position: Int): Int {
        return currentList.getOrNull(position)?.getViewType() ?: INVALID_TYPE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            PaymentMethodListItem.PAYMENT_METHODS_HEADER -> HeaderVH(
                PaymentMethodsListHeaderBinding.inflate(inflater, parent, false),
            )

            PaymentMethodListItem.STORED_PAYMENT_METHOD -> StoredPaymentMethodVH(
                RemovablePaymentMethodsListItemBinding.inflate(inflater, parent, false),
                onUnderlayExpandListener,
            )

            PaymentMethodListItem.PAYMENT_METHOD -> PaymentMethodVH(
                PaymentMethodsListItemBinding.inflate(inflater, parent, false),
            )

            PaymentMethodListItem.GIFT_CARD_PAYMENT_METHOD -> GiftCardPaymentMethodVH(
                PaymentMethodsListItemBinding.inflate(inflater, parent, false),
            )

            PaymentMethodListItem.PAYMENT_METHODS_NOTE -> NoteVH(
                PaymentMethodsListNoteBinding.inflate(inflater, parent, false),
            )

            else -> throw CheckoutException("Unexpected viewType on onCreateViewHolder - $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = currentList.getOrNull(position)
        when (holder) {
            is HeaderVH -> holder.bind(item as PaymentMethodHeader, onPaymentMethodSelectedCallback)
            is StoredPaymentMethodVH -> holder.bind(
                item as StoredPaymentMethodModel,
                onStoredPaymentRemovedCallback,
                onPaymentMethodSelectedCallback,
            )

            is PaymentMethodVH -> holder.bind(
                item as PaymentMethodModel,
                onPaymentMethodSelectedCallback,
            )

            is GiftCardPaymentMethodVH -> holder.bind(item as GiftCardPaymentMethodModel)
            is NoteVH -> holder.bind(item as PaymentMethodNote)
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)

        when (holder) {
            is StoredPaymentMethodVH -> holder.unbind()
            is PaymentMethodVH -> holder.unbind()
            is GiftCardPaymentMethodVH -> holder.unbind()
            is HeaderVH -> holder.unbind()
            is NoteVH -> holder.unbind()
        }
    }

    override fun getItemCount(): Int = currentList.size

    private class StoredPaymentMethodVH(
        private val binding: RemovablePaymentMethodsListItemBinding,
        private val onUnderlayExpandListener: ((AdyenSwipeToRevealLayout) -> Unit)? = null
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            model: StoredPaymentMethodModel,
            onStoredPaymentRemovedCallback: OnStoredPaymentRemovedCallback?,
            onPaymentMethodSelectedCallback: OnPaymentMethodSelectedCallback?
        ) {
            with(binding) {
                val storedPaymentMethodItem = model.mapToStoredPaymentMethodItem(root.context)
                bindStoredPaymentMethodItem(storedPaymentMethodItem)
                paymentMethodItemUnderlayButton.setOnClickListener {
                    showRemoveStoredPaymentDialog(
                        model,
                        onStoredPaymentRemovedCallback,
                    )
                }
                swipeToRevealLayout.apply {
                    setUnderlayListener { view ->
                        onUnderlayExpandListener?.invoke(view)
                    }
                    setOnMainClickListener {
                        onPaymentMethodSelectedCallback?.onStoredPaymentMethodSelected(model)
                    }
                    setDragLocked(!model.isRemovable)
                }
            }
        }

        private fun bindStoredPaymentMethodItem(model: StoredPaymentMethodItem) {
            with(binding) {
                textViewTitle.text = model.title
                imageViewLogo.loadLogo(
                    environment = model.environment,
                    txVariant = model.imageId,
                )
                textViewDetail.apply {
                    text = model.subtitle
                    isVisible = !model.subtitle.isNullOrEmpty()
                }
                textViewAmount.isVisible = false
            }
        }

        private fun showRemoveStoredPaymentDialog(
            model: StoredPaymentMethodModel,
            onStoredPaymentRemovedCallback: OnStoredPaymentRemovedCallback?
        ) {
            AlertDialog.Builder(binding.root.context)
                .setTitle(R.string.checkout_giftcard_remove_gift_cards_title)
                .setMessage(R.string.checkout_remove_stored_payment_method_body)
                .setPositiveButton(R.string.checkout_giftcard_remove_gift_cards_positive_button) { dialog, _ ->
                    onStoredPaymentRemovedCallback?.onStoredPaymentMethodRemoved(model)
                    dialog.dismiss()
                }
                .setNegativeButton(R.string.checkout_giftcard_remove_gift_cards_negative_button) { dialog, _ ->
                    binding.root.collapseUnderlay()
                    dialog.dismiss()
                }
                .show()
        }

        fun unbind() {
            binding.paymentMethodItemUnderlayButton.setOnClickListener(null)
            binding.swipeToRevealLayout.apply {
                removeUnderlayListener()
                setOnMainClickListener(null)
            }
        }
    }

    private class PaymentMethodVH(
        private val binding: PaymentMethodsListItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        private var disclaimerLinkActionId = View.NO_ID

        @SuppressLint("ClickableViewAccessibility")
        fun bind(
            model: PaymentMethodModel,
            onPaymentMethodSelectedCallback: OnPaymentMethodSelectedCallback?
        ) = with(binding) {
            textViewTitle.text = model.name
            textViewDetail.isVisible = false
            textViewDisclaimer.text = model.disclaimer?.let { createDisclaimerText(it) }
            textViewDisclaimer.isVisible = model.disclaimer != null
            textViewDisclaimer.setOnTouchListener(ClickableSpanTouchListener)
            bindDisclaimerLinkAction(model.disclaimer)

            imageViewLogo.borderEnabled = model.drawIconBorder
            imageViewLogo.loadLogo(
                environment = model.environment,
                txVariant = model.icon,
            )

            itemView.setOnClickListener {
                onPaymentMethodSelectedCallback?.onPaymentMethodSelected(model)
            }

            textViewAmount.isVisible = false

            recyclerViewBrandList.isVisible = model.brandList.isNotEmpty()
            val adapter = LogoTextAdapter(binding.root.context)
            recyclerViewBrandList.adapter = adapter
            adapter.submitList(model.brandList)
        }

        private fun createDisclaimerText(disclaimer: PaymentMethodDisclaimerModel): CharSequence {
            val link = disclaimer.link ?: return disclaimer.text
            val linkSpan = object : URLSpan(link.url) {
                override fun onClick(widget: View) = openDisclaimerLink(widget.context, url)
            }
            return SpannableString(disclaimer.text).apply {
                setSpan(linkSpan, link.start, link.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        private fun openDisclaimerLink(context: Context, url: String) {
            val isLaunched = CustomTabsLauncher.launchCustomTab(context, url.toUri())
            if (!isLaunched) {
                adyenLog(AdyenLogLevel.ERROR) { "Couldn't open disclaimer link in custom tab" }
            }
        }

        private fun bindDisclaimerLinkAction(disclaimer: PaymentMethodDisclaimerModel?) {
            ViewCompat.removeAccessibilityAction(itemView, disclaimerLinkActionId)
            val link = disclaimer?.link ?: return
            val linkText = disclaimer.text.substring(link.start, link.end)
            disclaimerLinkActionId = ViewCompat.addAccessibilityAction(itemView, linkText) { view, _ ->
                openDisclaimerLink(view.context, link.url)
                true
            }
        }

        fun unbind() {
            itemView.setOnClickListener(null)
        }
    }

    private class GiftCardPaymentMethodVH(
        private val binding: PaymentMethodsListItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: GiftCardPaymentMethodModel) = with(binding) {
            val context = binding.root.context
            textViewTitle.text = context.getString(R.string.last_four_digits_format, model.lastFour)
            imageViewLogo.loadLogo(
                environment = model.environment,
                txVariant = model.imageId,
            )
            if (model.transactionLimit == null || model.shopperLocale == null) {
                textViewDetail.isVisible = false
            } else {
                val value = CurrencyUtils.formatAmount(
                    model.transactionLimit,
                    model.shopperLocale,
                )
                textViewDetail.apply {
                    isVisible = true
                    text = context.getString(R.string.checkout_giftcard_max_transaction_limit, value)
                }
            }
            if (model.amount == null || model.shopperLocale == null) {
                textViewAmount.isVisible = false
            } else {
                val value = CurrencyUtils.formatAmount(
                    model.amount,
                    model.shopperLocale,
                )
                textViewAmount.apply {
                    isVisible = true
                    text = context.getString(R.string.checkout_negative_amount, value)
                }
            }
            itemView.setOnClickListener(null)
        }

        fun unbind() {
            itemView.setOnClickListener(null)
        }
    }

    private class HeaderVH(private val binding: PaymentMethodsListHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            model: PaymentMethodHeader,
            onPaymentMethodSelectedCallback: OnPaymentMethodSelectedCallback?
        ) = with(binding) {
            paymentMethodHeaderLabel.setText(model.titleResId)
            if (model.actionResId == null) {
                paymentMethodHeaderAction.isVisible = false
            } else {
                paymentMethodHeaderAction.apply {
                    isVisible = true
                    setText(model.actionResId)
                    setOnClickListener {
                        onPaymentMethodSelectedCallback?.onHeaderActionSelected(model)
                    }
                }
            }
        }

        fun unbind() {
            binding.paymentMethodHeaderAction.setOnClickListener(null)
        }
    }

    private class NoteVH(private val binding: PaymentMethodsListNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: PaymentMethodNote) = with(binding) {
            paymentMethodNote.text = model.note
        }

        fun unbind() = Unit
    }

    interface OnPaymentMethodSelectedCallback {
        fun onStoredPaymentMethodSelected(storedPaymentMethodModel: StoredPaymentMethodModel)
        fun onPaymentMethodSelected(paymentMethod: PaymentMethodModel)
        fun onHeaderActionSelected(header: PaymentMethodHeader)
    }

    interface OnStoredPaymentRemovedCallback {
        fun onStoredPaymentMethodRemoved(storedPaymentMethodModel: StoredPaymentMethodModel)
    }

    object PaymentMethodDiffCallback : DiffUtil.ItemCallback<PaymentMethodListItem>() {
        override fun areItemsTheSame(oldItem: PaymentMethodListItem, newItem: PaymentMethodListItem): Boolean =
            oldItem == newItem

        override fun areContentsTheSame(oldItem: PaymentMethodListItem, newItem: PaymentMethodListItem): Boolean =
            areItemsTheSame(oldItem, newItem)
    }

    internal data class StoredPaymentMethodItem(
        val title: String,
        val subtitle: String?,
        val imageId: String,
        val environment: Environment,
        val popUpMessage: String?
    )
}
