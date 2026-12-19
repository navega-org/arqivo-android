/*
 * Nextcloud Android client application
 *
 * @author Infomaniak Network SA
 * Copyright (C) 2020 Infomaniak Network SA
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later OR GPL-2.0-only
 */
package com.nextcloud.ui.dialog.account

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nextcloud.client.account.User
import com.nextcloud.client.di.Injectable
import com.nextcloud.utils.avatar.AvatarGenerationListener
import com.nextcloud.utils.avatar.AvatarGenerator
import com.nextcloud.utils.extensions.getParcelableArgument
import com.owncloud.android.R
import com.owncloud.android.databinding.DialogChooseAccountBinding
import com.owncloud.android.ui.activity.ManageAccountsActivity
import com.owncloud.android.utils.theme.ViewThemeUtils
import javax.inject.Inject

private const val ARG_CURRENT_USER_PARAM = "currentUser"

class ChooseAccountDialogFragment :
    DialogFragment(),
    AvatarGenerationListener,
    Injectable {
    private lateinit var dialogView: View
    private var currentUser: User? = null

    private var _binding: DialogChooseAccountBinding? = null
    val binding get() = _binding!!

    @Inject
    lateinit var viewThemeUtils: ViewThemeUtils

    @Inject
    lateinit var avatarGenerator: AvatarGenerator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            currentUser = it.getParcelableArgument(ARG_CURRENT_USER_PARAM, User::class.java)
        }
    }

    @SuppressLint("InflateParams")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogChooseAccountBinding.inflate(layoutInflater)
        dialogView = binding.root

        val builder = MaterialAlertDialogBuilder(requireContext())
            .setView(binding.root)

        viewThemeUtils.dialog.colorMaterialAlertDialogBackground(requireContext(), builder)

        return builder.create()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        currentUser?.let { user ->

            // Defining user picture
            binding.currentAccount.userIcon.tag = user.accountName
            avatarGenerator.setAccountAvatar(
                user,
                this,
                resources.getDimension(R.dimen.list_item_avatar_icon_radius),
                binding.currentAccount.userIcon
            )

            // Defining user texts, accounts, etc.
            binding.currentAccount.userName.text = user.toOwnCloudAccount().displayName
            binding.currentAccount.ticker.visibility = View.GONE
            binding.currentAccount.account.text = user.accountName

            // Defining user right indicator
            val icon = viewThemeUtils.platform.tintPrimaryDrawable(requireContext(), R.drawable.ic_check_circle)
            binding.currentAccount.accountMenu.setImageDrawable(icon)

            // Creating listeners for quick-actions
            binding.currentAccount.root.setOnClickListener {
                dismiss()
            }
            binding.removeAccount.setOnClickListener {
                val fragmentManager = requireActivity().supportFragmentManager
                dismiss()
                ManageAccountsActivity.openAccountRemovalDialog(user, fragmentManager)
            }
        }

        themeViews()
    }

    private fun themeViews() {
        viewThemeUtils.platform.themeDialogDivider(binding.separatorLine)
        viewThemeUtils.platform.themeDialog(binding.root)

        viewThemeUtils.material.colorMaterialTextButton(binding.removeAccount)
        viewThemeUtils.dialog.colorDialogMenuText(binding.removeAccount)
    }

    /**
     * Fragment creator
     */
    companion object {
        @JvmStatic
        fun newInstance(user: User) = ChooseAccountDialogFragment().apply {
            arguments = Bundle().apply {
                putParcelable(ARG_CURRENT_USER_PARAM, user)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        dialogView

    override fun shouldCallGeneratedCallback(tag: String?, callContext: Any?): Boolean =
        (callContext as ImageView).tag.toString() == tag

    override fun avatarGenerated(avatarDrawable: Drawable?, callContext: Any?) {
        if (_binding != null) {
            binding.currentAccount.userIcon.setImageDrawable(avatarDrawable)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        _binding = null
    }
}
